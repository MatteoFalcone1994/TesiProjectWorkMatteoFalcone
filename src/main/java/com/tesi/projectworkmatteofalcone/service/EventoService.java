package com.tesi.projectworkmatteofalcone.service;

import com.tesi.projectworkmatteofalcone.entity.EventoEntity;
import com.tesi.projectworkmatteofalcone.entity.PrenotazioneEntity;
import com.tesi.projectworkmatteofalcone.entity.UtenteEntity;
import com.tesi.projectworkmatteofalcone.exception.ConflittoException;
import com.tesi.projectworkmatteofalcone.model.Evento;
import com.tesi.projectworkmatteofalcone.model.EventoRequest;
import com.tesi.projectworkmatteofalcone.model.Prenotazione;
import com.tesi.projectworkmatteofalcone.model.PrenotazioneRequest;
import com.tesi.projectworkmatteofalcone.repository.EventoRepository;
import com.tesi.projectworkmatteofalcone.repository.PrenotazioneRepository;
import com.tesi.projectworkmatteofalcone.repository.UtenteRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/** Eventi e prenotazioni. */
@Service
public class EventoService {

    private final EventoRepository eventoRepo;
    private final PrenotazioneRepository prenotazioneRepo;
    private final UtenteRepository utenteRepo;

    public EventoService(EventoRepository eventoRepo, PrenotazioneRepository prenotazioneRepo,
                         UtenteRepository utenteRepo) {
        this.eventoRepo = eventoRepo;
        this.prenotazioneRepo = prenotazioneRepo;
        this.utenteRepo = utenteRepo;
    }

    @Transactional(readOnly = true)
    public List<Evento> getEventi() {
        Map<Long, Integer> prenotati = new HashMap<>();
        prenotazioneRepo.postiPerEvento().forEach(r -> prenotati.put((Long) r[0], ((Number) r[1]).intValue()));
        return eventoRepo.findAllByOrderByDataEventoAsc().stream()
                .map(e -> toDto(e, prenotati.getOrDefault(e.getId(), 0)))
                .toList();
    }

    @Transactional
    public Evento creaEvento(EventoRequest r) {
        EventoEntity e = new EventoEntity();
        e.setTitolo(r.titolo().trim());
        e.setDataEvento(r.data());
        e.setPostiTotali(r.postiTotali());
        e = eventoRepo.save(e);
        return toDto(e, 0);
    }

    @Transactional
    public Evento aggiornaEvento(Long id, EventoRequest r) {
        EventoEntity e = eventoRepo.findByIdForUpdate(id).orElseThrow(() -> new NoSuchElementException("Evento non trovato"));
        int prenotati = prenotazioneRepo.postiPrenotati(id);
        if (r.postiTotali() < prenotati) {
            throw new ConflittoException("I posti totali non possono essere inferiori ai " + prenotati + " gia' prenotati");
        }
        e.setTitolo(r.titolo().trim());
        e.setDataEvento(r.data());
        e.setPostiTotali(r.postiTotali());
        return toDto(e, prenotati);
    }

    @Transactional
    public void eliminaEvento(Long id) {
        EventoEntity e = eventoRepo.findByIdForUpdate(id).orElseThrow(() -> new NoSuchElementException("Evento non trovato"));
        if (prenotazioneRepo.existsByEventoId(id)) {
            throw new ConflittoException("L'evento ha gia' delle prenotazioni: annullarle prima di eliminarlo");
        }
        eventoRepo.delete(e);
    }

    /**
     * Registra una prenotazione per l'utente autenticato. La riga dell'evento viene bloccata (lock pessimistico)
     * cosi' che verifica della disponibilita' e inserimento siano atomici anche con richieste concorrenti.
     */
    @Transactional
    public Prenotazione prenota(String emailUtente, PrenotazioneRequest richiesta) {
        EventoEntity evento = eventoRepo.findByIdForUpdate(richiesta.eventoId())
                .orElseThrow(() -> new NoSuchElementException("Evento non trovato"));
        UtenteEntity utente = utenteRepo.findByEmailIgnoreCase(emailUtente)
                .orElseThrow(() -> new NoSuchElementException("Utente non trovato"));
        int disponibili = evento.getPostiTotali() - prenotazioneRepo.postiPrenotati(evento.getId());
        if (richiesta.numeroPosti() < 1) {
            throw new IllegalArgumentException("Occorre prenotare almeno un posto");
        }
        if (richiesta.numeroPosti() > disponibili) {
            throw new IllegalArgumentException("Posti non disponibili: ne restano " + disponibili);
        }
        PrenotazioneEntity p = new PrenotazioneEntity();
        p.setEvento(evento);
        p.setUtente(utente);
        p.setNumeroPosti(richiesta.numeroPosti());
        return toDto(prenotazioneRepo.save(p));
    }

    @Transactional(readOnly = true)
    public List<Prenotazione> tutteLePrenotazioni() {
        return prenotazioneRepo.tutte().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<Prenotazione> miePrenotazioni(String emailUtente) {
        UtenteEntity u = utenteRepo.findByEmailIgnoreCase(emailUtente)
                .orElseThrow(() -> new NoSuchElementException("Utente non trovato"));
        return prenotazioneRepo.perUtente(u.getId()).stream().map(this::toDto).toList();
    }

    /** Annulla una prenotazione: consentito al proprietario o a un amministratore. I posti tornano disponibili. */
    @Transactional
    public void annulla(Long id, String emailUtente, boolean admin) {
        PrenotazioneEntity p = prenotazioneRepo.trova(id)
                .orElseThrow(() -> new NoSuchElementException("Prenotazione non trovata"));
        if (!admin && !p.getUtente().getEmail().equalsIgnoreCase(emailUtente)) {
            throw new AccessDeniedException("Non puoi annullare la prenotazione di un altro utente");
        }
        prenotazioneRepo.delete(p);
    }

    private Evento toDto(EventoEntity e, int prenotati) {
        return new Evento(e.getId(), e.getTitolo(), e.getDataEvento().toString(), e.getPostiTotali(), prenotati);
    }

    private Prenotazione toDto(PrenotazioneEntity p) {
        return new Prenotazione(p.getId(), p.getEvento().getId(), p.getEvento().getTitolo(), p.getUtente().getNome(),
                p.getUtente().getEmail(), p.getNumeroPosti(), p.getCreataIl());
    }
}
