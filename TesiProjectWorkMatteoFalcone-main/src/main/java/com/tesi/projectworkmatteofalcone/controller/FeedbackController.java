package com.tesi.projectworkmatteofalcone.controller;

import com.tesi.projectworkmatteofalcone.model.Feedback;
import com.tesi.projectworkmatteofalcone.model.FeedbackRequest;
import com.tesi.projectworkmatteofalcone.service.FeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
@Tag(name = "Feedback")
public class FeedbackController {

    private final FeedbackService service;

    public FeedbackController(FeedbackService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Elenco feedback (ADMIN)")
    public List<Feedback> feedback() {
        return service.getFeedback();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Invia un feedback (utente autenticato)")
    public Feedback invia(@Valid @RequestBody FeedbackRequest r, Authentication auth) {
        return service.aggiungi(auth.getName(), r);
    }
}
