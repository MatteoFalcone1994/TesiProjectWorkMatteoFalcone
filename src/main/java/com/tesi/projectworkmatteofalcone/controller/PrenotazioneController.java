package com.tesi.projectworkmatteofalcone.controller;

import com.tesi.projectworkmatteofalcone.model.Prenotazione;
import com.tesi.projectworkmatteofalcone.model.PrenotazioneRequest;
import com.tesi.projectworkmatteofalcone.service.EventoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prenotazioni")
@Tag(name = "Prenotazioni")
public class PrenotazioneController {

    private final EventoService service;

    public PrenotazioneController(EventoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Prenota posti per un evento (utente autenticato)")
    public Prenotazione prenota(@Valid @RequestBody PrenotazioneRequest r, Authentication auth) {
        return service.prenota(auth.getName(), r);
    }

    @GetMapping("/mie")
    @Operation(summary = "Prenotazioni dell'utente autenticato")
    public List<Prenotazione> mie(Authentication auth) {
        return service.miePrenotazioni(auth.getName());
    }

    @GetMapping
    @Operation(summary = "Tutte le prenotazioni (ADMIN)")
    public List<Prenotazione> tutte() {
        return service.tutteLePrenotazioni();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Annulla una prenotazione (proprietario o ADMIN)")
    public void annulla(@PathVariable Long id, Authentication auth) {
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        service.annulla(id, auth.getName(), admin);
    }
}
