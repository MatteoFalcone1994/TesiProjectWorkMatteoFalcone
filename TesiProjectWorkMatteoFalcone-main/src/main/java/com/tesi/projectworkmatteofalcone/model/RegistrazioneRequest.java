package com.tesi.projectworkmatteofalcone.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistrazioneRequest(
        @NotBlank(message = "Il nome e' obbligatorio") @Size(max = 100) String nome,
        @NotBlank(message = "L'email e' obbligatoria") @Email(message = "Email non valida") @Size(max = 150) String email,
        @NotBlank(message = "La password e' obbligatoria") @Size(min = 6, max = 72, message = "La password deve avere almeno 6 caratteri")
        String password) {
}
