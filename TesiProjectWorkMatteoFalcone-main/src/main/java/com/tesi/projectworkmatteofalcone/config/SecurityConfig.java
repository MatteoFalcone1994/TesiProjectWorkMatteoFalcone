package com.tesi.projectworkmatteofalcone.config;

import com.tesi.projectworkmatteofalcone.entity.UtenteEntity;
import com.tesi.projectworkmatteofalcone.repository.UtenteRepository;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Sicurezza stateless con HTTP Basic: le credenziali vengono verificate a ogni richiesta contro l'hash BCrypt
 * salvato nel database. I ruoli sono VISITATORE e ADMIN.
 */
@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(UtenteRepository repo) {
        return email -> {
            UtenteEntity u = repo.findByEmailIgnoreCase(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Utente non trovato"));
            if (u.getPassword() == null) {
                throw new UsernameNotFoundException("Utente senza credenziali");
            }
            return User.withUsername(u.getEmail()).password(u.getPassword()).roles(u.getRuolo()).build();
        };
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) {
        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(b -> b.authenticationEntryPoint((req, res, ex) -> json(res, 401, "Autenticazione richiesta")))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) -> json(res, 401, "Autenticazione richiesta"))
                        .accessDeniedHandler((req, res, ex) -> json(res, 403, "Accesso negato")))
                .authorizeHttpRequests(a -> a
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/registrazione").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/opere/**", "/api/categorie", "/api/eventi").permitAll()
                        .requestMatchers("/api/auth/me").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/prenotazioni", "/api/feedback").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/prenotazioni/mie").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/prenotazioni/*").authenticated()
                        .requestMatchers("/api/**").hasRole(UtenteEntity.ADMIN)
                        .anyRequest().denyAll());
        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration c = new CorsConfiguration();
        c.setAllowedOrigins(List.of("http://localhost:4200"));
        c.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        c.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource s = new UrlBasedCorsConfigurationSource();
        s.registerCorsConfiguration("/api/**", c);
        return s;
    }

    private static void json(HttpServletResponse res, int stato, String messaggio) throws java.io.IOException {
        res.setStatus(stato);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        res.getWriter().write("{\"errore\":\"" + messaggio + "\"}");
    }
}
