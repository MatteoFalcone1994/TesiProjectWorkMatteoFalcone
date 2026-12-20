package com.tesi.projectworkmatteofalcone.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/** Traduce le eccezioni in risposte JSON uniformi {"errore": "..."}. */
@RestControllerAdvice
public class GestoreErrori {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> richiestaNonValida(IllegalArgumentException e) {
        return risposta(HttpStatus.BAD_REQUEST, e.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validazione(MethodArgumentNotValidException e) {
        Map<String, String> campi = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> campi.putIfAbsent(f.getField(), f.getDefaultMessage()));
        String messaggio = campi.isEmpty() ? "Dati non validi" : campi.values().iterator().next();
        return risposta(HttpStatus.BAD_REQUEST, messaggio, campi);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> corpoIllegibile(HttpMessageNotReadableException e) {
        return risposta(HttpStatus.BAD_REQUEST, "Corpo della richiesta non valido", null);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, Object>> nonTrovato(NoSuchElementException e) {
        return risposta(HttpStatus.NOT_FOUND, e.getMessage(), null);
    }

    @ExceptionHandler({ConflittoException.class, DataIntegrityViolationException.class})
    public ResponseEntity<Map<String, Object>> conflitto(RuntimeException e) {
        String m = e instanceof ConflittoException ? e.getMessage() : "Operazione non consentita dai vincoli dei dati";
        return risposta(HttpStatus.CONFLICT, m, null);
    }

    private ResponseEntity<Map<String, Object>> risposta(HttpStatus stato, String messaggio, Map<String, String> campi) {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("errore", messaggio);
        if (campi != null && !campi.isEmpty()) {
            corpo.put("campi", campi);
        }
        return ResponseEntity.status(stato).body(corpo);
    }
}
