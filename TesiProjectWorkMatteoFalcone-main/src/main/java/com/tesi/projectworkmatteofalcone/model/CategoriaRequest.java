package com.tesi.projectworkmatteofalcone.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(@NotBlank(message = "Il nome e' obbligatorio") @Size(max = 100) String nome) {
}
