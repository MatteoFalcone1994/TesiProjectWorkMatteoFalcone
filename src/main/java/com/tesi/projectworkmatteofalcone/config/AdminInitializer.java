package com.tesi.projectworkmatteofalcone.config;

import com.tesi.projectworkmatteofalcone.entity.UtenteEntity;
import com.tesi.projectworkmatteofalcone.repository.UtenteRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Imposta la password iniziale degli amministratori creati dalle migrazioni (che non possono contenere
 * l'hash). La password e' configurabile con la proprieta' museo.admin.password.
 */
@Configuration
public class AdminInitializer {

    @Bean
    ApplicationRunner inizializzaAdmin(UtenteRepository repo, PasswordEncoder encoder,
                                       @Value("${museo.admin.password:admin123}") String password) {
        return args -> repo.findAll().stream()
                .filter(u -> UtenteEntity.ADMIN.equals(u.getRuolo()) && u.getPassword() == null)
                .forEach(u -> {
                    u.setPassword(encoder.encode(password));
                    repo.save(u);
                });
    }
}
