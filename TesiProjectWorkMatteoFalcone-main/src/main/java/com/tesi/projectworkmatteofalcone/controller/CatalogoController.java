package com.tesi.projectworkmatteofalcone.controller;

import com.tesi.projectworkmatteofalcone.model.*;
import com.tesi.projectworkmatteofalcone.service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Catalogo")
public class CatalogoController {

    private final CatalogoService service;

    public CatalogoController(CatalogoService service) {
        this.service = service;
    }

    @GetMapping("/opere")
    @Operation(summary = "Elenco opere, con filtri opzionali per categoria e testo (titolo/autore)")
    public List<Opera> opere(@RequestParam(required = false) Long categoriaId, @RequestParam(required = false) String q) {
        return service.cercaOpere(categoriaId, q);
    }

    @GetMapping("/opere/{id}")
    public Opera opera(@PathVariable Long id) {
        return service.getOpera(id);
    }

    @PostMapping("/opere")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un'opera (ADMIN)")
    public Opera creaOpera(@Valid @RequestBody OperaRequest r) {
        return service.creaOpera(r);
    }

    @PutMapping("/opere/{id}")
    @Operation(summary = "Modifica un'opera (ADMIN)")
    public Opera aggiornaOpera(@PathVariable Long id, @Valid @RequestBody OperaRequest r) {
        return service.aggiornaOpera(id, r);
    }

    @DeleteMapping("/opere/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un'opera (ADMIN)")
    public void eliminaOpera(@PathVariable Long id) {
        service.eliminaOpera(id);
    }

    @GetMapping("/categorie")
    public List<Categoria> categorie() {
        return service.getCategorie();
    }

    @PostMapping("/categorie")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea una categoria (ADMIN)")
    public Categoria creaCategoria(@Valid @RequestBody CategoriaRequest r) {
        return service.creaCategoria(r);
    }

    @PutMapping("/categorie/{id}")
    @Operation(summary = "Rinomina una categoria (ADMIN)")
    public Categoria aggiornaCategoria(@PathVariable Long id, @Valid @RequestBody CategoriaRequest r) {
        return service.aggiornaCategoria(id, r);
    }

    @DeleteMapping("/categorie/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina una categoria senza opere (ADMIN)")
    public void eliminaCategoria(@PathVariable Long id) {
        service.eliminaCategoria(id);
    }
}
