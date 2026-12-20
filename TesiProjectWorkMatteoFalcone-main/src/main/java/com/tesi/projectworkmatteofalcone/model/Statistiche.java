package com.tesi.projectworkmatteofalcone.model;

import java.util.List;
import java.util.Map;

public record Statistiche(
        long totaleOpere, long totaleUtenti, long totaleEventi, long totalePrenotazioni,
        long totalePostiPrenotati, long totaleFeedback, double votoMedio, double tassoOccupazione,
        List<EventoStat> eventi, Map<Integer, Long> distribuzioneVoti, List<PuntoSerie> prenotazioniPerGiorno) {

    public record EventoStat(Long id, String titolo, String data, int postiTotali, int postiPrenotati,
                             double occupazione, double votoMedio, long numeroFeedback) {
    }

    public record PuntoSerie(String giorno, long prenotazioni, long posti) {
    }
}
