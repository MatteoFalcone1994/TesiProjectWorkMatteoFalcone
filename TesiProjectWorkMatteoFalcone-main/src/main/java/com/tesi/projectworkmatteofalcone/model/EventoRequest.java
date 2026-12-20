package com.tesi.projectworkmatteofalcone.model;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record EventoRequest(
        @NotBlank(message = "Il titolo e' obbligatorio") @Size(max = 200) String titolo,
        @NotNull(message = "La data e' obbligatoria") LocalDate data,
        @NotNull(message = "I posti totali sono obbligatori") @Min(value = 1, message = "I posti devono essere almeno 1")
        Integer postiTotali) {
}
