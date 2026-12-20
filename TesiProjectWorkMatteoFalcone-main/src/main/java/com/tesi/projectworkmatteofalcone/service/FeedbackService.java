package com.tesi.projectworkmatteofalcone.service;

import com.tesi.projectworkmatteofalcone.entity.EventoEntity;
import com.tesi.projectworkmatteofalcone.entity.FeedbackEntity;
import com.tesi.projectworkmatteofalcone.entity.UtenteEntity;
import com.tesi.projectworkmatteofalcone.model.Feedback;
import com.tesi.projectworkmatteofalcone.model.FeedbackRequest;
import com.tesi.projectworkmatteofalcone.repository.EventoRepository;
import com.tesi.projectworkmatteofalcone.repository.FeedbackRepository;
import com.tesi.projectworkmatteofalcone.repository.UtenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepo;
    private final UtenteRepository utenteRepo;
    private final EventoRepository eventoRepo;

    public FeedbackService(FeedbackRepository feedbackRepo, UtenteRepository utenteRepo, EventoRepository eventoRepo) {
        this.feedbackRepo = feedbackRepo;
        this.utenteRepo = utenteRepo;
        this.eventoRepo = eventoRepo;
    }

    @Transactional(readOnly = true)
    public List<Feedback> getFeedback() {
        return feedbackRepo.tutti().stream().map(this::toDto).toList();
    }

    @Transactional
    public Feedback aggiungi(String emailUtente, FeedbackRequest r) {
        if (r.voto() < 1 || r.voto() > 5) {
            throw new IllegalArgumentException("Il voto deve essere tra 1 e 5");
        }
        UtenteEntity utente = utenteRepo.findByEmailIgnoreCase(emailUtente)
                .orElseThrow(() -> new NoSuchElementException("Utente non trovato"));
        FeedbackEntity f = new FeedbackEntity();
        f.setUtente(utente);
        f.setNome(utente.getNome());
        f.setVoto(r.voto());
        f.setCommento(r.commento());
        if (r.eventoId() != null) {
            EventoEntity evento = eventoRepo.findById(r.eventoId())
                    .orElseThrow(() -> new IllegalArgumentException("Evento inesistente"));
            f.setEvento(evento);
        }
        return toDto(feedbackRepo.save(f));
    }

    private Feedback toDto(FeedbackEntity f) {
        EventoEntity e = f.getEvento();
        return new Feedback(f.getId(), f.getNome(), f.getVoto(), f.getCommento(),
                e == null ? null : e.getId(), e == null ? null : e.getTitolo(), f.getCreatoIl());
    }
}
