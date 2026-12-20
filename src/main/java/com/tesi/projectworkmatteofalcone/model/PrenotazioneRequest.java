package com.tesi.projectworkmatteofalcone.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PrenotazioneRequest(
        @NotNull(message = "L'evento e' obbligatorio") Long eventoId,
        @Min(value = 1, message = "Occorre prenotare almeno un posto") int numeroPosti) {
}
