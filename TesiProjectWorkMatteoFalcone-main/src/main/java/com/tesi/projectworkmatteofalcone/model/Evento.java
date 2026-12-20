package com.tesi.projectworkmatteofalcone.model;

public record Evento(Long id, String titolo, String data, int postiTotali, int postiPrenotati) {

    public int postiDisponibili() {
        return postiTotali - postiPrenotati;
    }
}
