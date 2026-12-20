package com.tesi.projectworkmatteofalcone.controller;

import com.tesi.projectworkmatteofalcone.model.Evento;
import com.tesi.projectworkmatteofalcone.model.EventoRequest;
import com.tesi.projectworkmatteofalcone.service.EventoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/eventi")
@Tag(name = "Eventi")
public class EventoController {

    private final EventoService service;

    public EventoController(EventoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Elenco eventi con posti disponibili")
    public List<Map<String, Object>> eventi() {
        return service.getEventi().stream().map(this::vista).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un evento (ADMIN)")
    public Map<String, Object> crea(@Valid @RequestBody EventoRequest r) {
        return vista(service.creaEvento(r));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifica un evento (ADMIN)")
    public Map<String, Object> aggiorna(@PathVariable Long id, @Valid @RequestBody EventoRequest r) {
        return vista(service.aggiornaEvento(id, r));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un evento senza prenotazioni (ADMIN)")
    public void elimina(@PathVariable Long id) {
        service.eliminaEvento(id);
    }

    private Map<String, Object> vista(Evento e) {
        return Map.of("id", e.id(), "titolo", e.titolo(), "data", e.data(),
                "postiTotali", e.postiTotali(), "postiDisponibili", e.postiDisponibili());
    }
}
