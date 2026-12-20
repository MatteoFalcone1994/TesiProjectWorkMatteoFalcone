package com.tesi.projectworkmatteofalcone.model;

import jakarta.validation.constraints.*;

public record OperaRequest(
        @NotBlank(message = "Il titolo e' obbligatorio") @Size(max = 200) String titolo,
        @NotBlank(message = "L'autore e' obbligatorio") @Size(max = 150) String autore,
        @NotNull(message = "L'anno e' obbligatorio") @Min(value = -3000, message = "Anno non valido")
        @Max(value = 2100, message = "Anno non valido") Integer anno,
        @Size(max = 5000) String descrizione,
        @NotNull(message = "La categoria e' obbligatoria") Long categoriaId) {
}
