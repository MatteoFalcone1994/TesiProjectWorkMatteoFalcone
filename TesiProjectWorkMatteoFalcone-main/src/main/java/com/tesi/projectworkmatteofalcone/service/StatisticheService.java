package com.tesi.projectworkmatteofalcone.service;

import com.tesi.projectworkmatteofalcone.model.Statistiche;
import com.tesi.projectworkmatteofalcone.model.Statistiche.EventoStat;
import com.tesi.projectworkmatteofalcone.model.Statistiche.PuntoSerie;
import com.tesi.projectworkmatteofalcone.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/** Indicatori della dashboard, calcolati con query aggregate sul database. */
@Service
public class StatisticheService {

    private final OperaRepository operaRepo;
    private final EventoRepository eventoRepo;
    private final PrenotazioneRepository prenotazioneRepo;
    private final FeedbackRepository feedbackRepo;
    private final UtenteRepository utenteRepo;

    public StatisticheService(OperaRepository operaRepo, EventoRepository eventoRepo,
                              PrenotazioneRepository prenotazioneRepo, FeedbackRepository feedbackRepo,
                              UtenteRepository utenteRepo) {
        this.operaRepo = operaRepo;
        this.eventoRepo = eventoRepo;
        this.prenotazioneRepo = prenotazioneRepo;
        this.feedbackRepo = feedbackRepo;
        this.utenteRepo = utenteRepo;
    }

    @Transactional(readOnly = true)
    public Statistiche calcola() {
        Map<Long, Integer> prenotati = new HashMap<>();
        prenotazioneRepo.postiPerEvento().forEach(r -> prenotati.put((Long) r[0], ((Number) r[1]).intValue()));
        Map<Long, double[]> voti = new HashMap<>();
        feedbackRepo.votiPerEvento().forEach(r ->
                voti.put((Long) r[0], new double[]{((Number) r[1]).doubleValue(), ((Number) r[2]).doubleValue()}));

        List<EventoStat> eventi = new ArrayList<>();
        long postiTotali = 0;
        for (var e : eventoRepo.findAllByOrderByDataEventoAsc()) {
            int p = prenotati.getOrDefault(e.getId(), 0);
            double[] v = voti.getOrDefault(e.getId(), new double[]{0, 0});
            postiTotali += e.getPostiTotali();
            eventi.add(new EventoStat(e.getId(), e.getTitolo(), e.getDataEvento().toString(), e.getPostiTotali(), p,
                    arrotonda(100.0 * p / e.getPostiTotali()), arrotonda(v[0]), (long) v[1]));
        }

        Map<Integer, Long> distribuzione = new LinkedHashMap<>();
        for (int voto = 1; voto <= 5; voto++) {
            distribuzione.put(voto, 0L);
        }
        feedbackRepo.distribuzioneVoti().forEach(r -> distribuzione.put(((Number) r[0]).intValue(), ((Number) r[1]).longValue()));

        List<PuntoSerie> serie = prenotazioneRepo.serieGiornaliera().stream()
                .map(r -> new PuntoSerie(String.valueOf(r[0]), ((Number) r[1]).longValue(), ((Number) r[2]).longValue()))
                .toList();

        long postiPrenotati = prenotazioneRepo.totalePostiPrenotati();
        return new Statistiche(operaRepo.count(), utenteRepo.count(), eventoRepo.count(), prenotazioneRepo.count(),
                postiPrenotati, feedbackRepo.count(), arrotonda(feedbackRepo.votoMedio()),
                postiTotali == 0 ? 0 : arrotonda(100.0 * postiPrenotati / postiTotali), eventi, distribuzione, serie);
    }

    private static double arrotonda(double v) {
        return Math.round(v * 10) / 10.0;
    }
}
