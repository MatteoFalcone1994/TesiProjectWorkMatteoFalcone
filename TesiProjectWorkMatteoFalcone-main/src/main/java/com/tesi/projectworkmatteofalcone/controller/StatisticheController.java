package com.tesi.projectworkmatteofalcone.controller;

import com.tesi.projectworkmatteofalcone.model.Statistiche;
import com.tesi.projectworkmatteofalcone.service.StatisticheService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistiche")
@Tag(name = "Dashboard")
public class StatisticheController {

    private final StatisticheService service;

    public StatisticheController(StatisticheService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Indicatori della dashboard (ADMIN)")
    public Statistiche statistiche() {
        return service.calcola();
    }
}
