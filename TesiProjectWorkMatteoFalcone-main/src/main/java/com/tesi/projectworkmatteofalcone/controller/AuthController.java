package com.tesi.projectworkmatteofalcone.controller;

import com.tesi.projectworkmatteofalcone.model.RegistrazioneRequest;
import com.tesi.projectworkmatteofalcone.model.Utente;
import com.tesi.projectworkmatteofalcone.service.UtenteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticazione")
public class AuthController {

    private final UtenteService utenteService;

    public AuthController(UtenteService utenteService) {
        this.utenteService = utenteService;
    }

    @PostMapping("/registrazione")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra un nuovo visitatore")
    public Utente registrazione(@Valid @RequestBody RegistrazioneRequest richiesta) {
        return utenteService.registra(richiesta);
    }

    @GetMapping("/me")
    @Operation(summary = "Profilo dell'utente autenticato (usato anche per verificare le credenziali HTTP Basic)")
    public Utente me(Authentication auth) {
        return utenteService.profilo(auth.getName());
    }
}
