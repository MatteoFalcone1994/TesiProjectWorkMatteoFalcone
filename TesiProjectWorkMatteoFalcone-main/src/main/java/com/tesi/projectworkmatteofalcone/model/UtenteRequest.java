package com.tesi.projectworkmatteofalcone.model;

import jakarta.validation.constraints.*;

/** Richiesta amministrativa di creazione/modifica utente; la password e' obbligatoria solo in creazione. */
public record UtenteRequest(
        @NotBlank(message = "Il nome e' obbligatorio") @Size(max = 100) String nome,
        @NotBlank(message = "L'email e' obbligatoria") @Email(message = "Email non valida") @Size(max = 150) String email,
        @Pattern(regexp = "VISITATORE|ADMIN", message = "Il ruolo deve essere VISITATORE o ADMIN") String ruolo,
        @Size(min = 6, max = 72, message = "La password deve avere almeno 6 caratteri") String password) {
}
