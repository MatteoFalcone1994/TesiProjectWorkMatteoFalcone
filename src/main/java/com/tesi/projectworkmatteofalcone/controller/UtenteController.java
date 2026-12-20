package com.tesi.projectworkmatteofalcone.controller;

import com.tesi.projectworkmatteofalcone.model.Utente;
import com.tesi.projectworkmatteofalcone.model.UtenteRequest;
import com.tesi.projectworkmatteofalcone.service.UtenteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/utenti")
@Tag(name = "Utenti (ADMIN)")
public class UtenteController {

    private final UtenteService service;

    public UtenteController(UtenteService service) {
        this.service = service;
    }

    @GetMapping
    public List<Utente> elenco() {
        return service.elenco();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Utente crea(@Valid @RequestBody UtenteRequest r) {
        return service.creaAmministrativo(r);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifica nome, email, ruolo ed eventualmente la password")
    public Utente aggiorna(@PathVariable Long id, @Valid @RequestBody UtenteRequest r, Authentication auth) {
        return service.aggiorna(id, r, auth.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void elimina(@PathVariable Long id, Authentication auth) {
        service.elimina(id, auth.getName());
    }
}
