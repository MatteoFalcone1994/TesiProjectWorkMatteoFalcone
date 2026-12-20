package com.tesi.projectworkmatteofalcone.exception;

/** Operazione in conflitto con lo stato dei dati (HTTP 409). */
public class ConflittoException extends RuntimeException {
    public ConflittoException(String message) {
        super(message);
    }
}
