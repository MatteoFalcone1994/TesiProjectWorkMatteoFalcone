package com.tesi.projectworkmatteofalcone.model;

public record Opera(Long id, String titolo, String autore, int anno, String descrizione,
                    Long categoriaId, String categoria) {
}
