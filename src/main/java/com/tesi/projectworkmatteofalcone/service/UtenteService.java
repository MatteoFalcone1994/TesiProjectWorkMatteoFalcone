package com.tesi.projectworkmatteofalcone.service;

import com.tesi.projectworkmatteofalcone.entity.UtenteEntity;
import com.tesi.projectworkmatteofalcone.exception.ConflittoException;
import com.tesi.projectworkmatteofalcone.model.RegistrazioneRequest;
import com.tesi.projectworkmatteofalcone.model.Utente;
import com.tesi.projectworkmatteofalcone.model.UtenteRequest;
import com.tesi.projectworkmatteofalcone.repository.PrenotazioneRepository;
import com.tesi.projectworkmatteofalcone.repository.UtenteRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

/** Registrazione e amministrazione degli utenti. */
@Service
public class UtenteService {

    private final UtenteRepository utenteRepo;
    private final PrenotazioneRepository prenotazioneRepo;
    private final PasswordEncoder encoder;

    public UtenteService(UtenteRepository utenteRepo, PrenotazioneRepository prenotazioneRepo, PasswordEncoder encoder) {
        this.utenteRepo = utenteRepo;
        this.prenotazioneRepo = prenotazioneRepo;
        this.encoder = encoder;
    }

    @Transactional
    public Utente registra(RegistrazioneRequest r) {
        return crea(r.nome(), r.email(), r.password(), UtenteEntity.VISITATORE);
    }

    @Transactional(readOnly = true)
    public Utente profilo(String email) {
        return toDto(utenteRepo.findByEmailIgnoreCase(email).orElseThrow(() -> new NoSuchElementException("Utente non trovato")));
    }

    @Transactional(readOnly = true)
    public List<Utente> elenco() {
        return utenteRepo.findAllByOrderByNomeAsc().stream().map(this::toDto).toList();
    }

    @Transactional
    public Utente creaAmministrativo(UtenteRequest r) {
        if (r.password() == null || r.password().isBlank()) {
            throw new IllegalArgumentException("La password e' obbligatoria");
        }
        return crea(r.nome(), r.email(), r.password(), r.ruolo() == null ? UtenteEntity.VISITATORE : r.ruolo());
    }

    @Transactional
    public Utente aggiorna(Long id, UtenteRequest r, String emailRichiedente) {
        UtenteEntity u = trova(id);
        String email = r.email().trim();
        if (utenteRepo.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflittoException("Email gia' registrata");
        }
        String ruolo = r.ruolo() == null ? u.getRuolo() : r.ruolo();
        boolean retrocessione = UtenteEntity.ADMIN.equals(u.getRuolo()) && !UtenteEntity.ADMIN.equals(ruolo);
        if (retrocessione && u.getEmail().equalsIgnoreCase(emailRichiedente)) {
            throw new ConflittoException("Non puoi rimuovere il ruolo di amministratore a te stesso");
        }
        if (retrocessione && utenteRepo.countByRuolo(UtenteEntity.ADMIN) <= 1) {
            throw new ConflittoException("Deve esistere almeno un amministratore");
        }
        u.setNome(r.nome().trim());
        u.setEmail(email);
        u.setRuolo(ruolo);
        if (r.password() != null && !r.password().isBlank()) {
            u.setPassword(encoder.encode(r.password()));
        }
        return toDto(u);
    }

    @Transactional
    public void elimina(Long id, String emailRichiedente) {
        UtenteEntity u = trova(id);
        if (u.getEmail().equalsIgnoreCase(emailRichiedente)) {
            throw new ConflittoException("Non puoi eliminare il tuo stesso account");
        }
        if (prenotazioneRepo.existsByUtenteId(id)) {
            throw new ConflittoException("L'utente ha delle prenotazioni: annullarle prima di eliminarlo");
        }
        utenteRepo.delete(u);
    }

    private Utente crea(String nome, String email, String password, String ruolo) {
        String mail = email.trim();
        if (utenteRepo.existsByEmailIgnoreCase(mail)) {
            throw new ConflittoException("Email gia' registrata");
        }
        UtenteEntity u = new UtenteEntity();
        u.setNome(nome.trim());
        u.setEmail(mail);
        u.setRuolo(ruolo);
        u.setPassword(encoder.encode(password));
        return toDto(utenteRepo.save(u));
    }

    private UtenteEntity trova(Long id) {
        return utenteRepo.findById(id).orElseThrow(() -> new NoSuchElementException("Utente non trovato"));
    }

    private Utente toDto(UtenteEntity u) {
        return new Utente(u.getId(), u.getNome(), u.getEmail(), u.getRuolo());
    }
}
