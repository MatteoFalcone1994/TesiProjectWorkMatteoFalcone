package com.tesi.projectworkmatteofalcone.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record FeedbackRequest(
        Long eventoId,
        @Min(value = 1, message = "Il voto deve essere tra 1 e 5") @Max(value = 5, message = "Il voto deve essere tra 1 e 5")
        int voto,
        @Size(max = 2000, message = "Il commento e' troppo lungo") String commento) {
}
