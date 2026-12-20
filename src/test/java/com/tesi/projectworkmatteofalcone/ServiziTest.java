package com.tesi.projectworkmatteofalcone;

import com.tesi.projectworkmatteofalcone.exception.ConflittoException;
import com.tesi.projectworkmatteofalcone.model.*;
import com.tesi.projectworkmatteofalcone.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/** Test del livello service (logica di business) su database H2 in modalita' MySQL. */
@SpringBootTest
@Transactional
class ServiziTest {

    @Autowired CatalogoService catalogo;
    @Autowired EventoService eventi;
    @Autowired FeedbackService feedback;
    @Autowired UtenteService utenti;
    @Autowired StatisticheService statistiche;

    private Utente nuovoUtente(String email) {
        return utenti.registra(new RegistrazioneRequest("Mario", email, "password1"));
    }

    private Long primoEvento() {
        return eventi.getEventi().get(0).id();
    }

    @Test
    void datiInizialiCaricati() {
        assertEquals(6, catalogo.cercaOpere(null, null).size());
        assertEquals(3, catalogo.getCategorie().size());
        assertEquals(3, eventi.getEventi().size());
    }

    @Test
    void ricercaOpereFiltraPerCategoriaETesto() {
        Long scultura = catalogo.getCategorie().stream().filter(c -> c.nome().equals("Scultura")).findFirst().orElseThrow().id();
        assertEquals(2, catalogo.cercaOpere(scultura, null).size());
        assertEquals(1, catalogo.cercaOpere(null, "LEONARDO").size());
        assertEquals(1, catalogo.cercaOpere(scultura, "david").size());
        assertTrue(catalogo.cercaOpere(null, "inesistente").isEmpty());
    }

    @Test
    void crudOpera() {
        Long cat = catalogo.getCategorie().get(0).id();
        Opera o = catalogo.creaOpera(new OperaRequest("Nuova", "Autore", 1900, "d", cat));
        assertNotNull(o.id());
        Opera m = catalogo.aggiornaOpera(o.id(), new OperaRequest("Modificata", "Autore", 1901, null, cat));
        assertEquals("Modificata", m.titolo());
        catalogo.eliminaOpera(o.id());
        assertThrows(java.util.NoSuchElementException.class, () -> catalogo.getOpera(o.id()));
    }

    @Test
    void categoriaConOpereNonEliminabile() {
        Long cat = catalogo.getCategorie().get(0).id();
        assertThrows(ConflittoException.class, () -> catalogo.eliminaCategoria(cat));
    }

    @Test
    void categoriaDuplicataRifiutata() {
        assertThrows(ConflittoException.class, () -> catalogo.creaCategoria(new CategoriaRequest("pittura")));
    }

    @Test
    void prenotazioneRiduceIPostiDisponibili() {
        nuovoUtente("mario@test.it");
        Long ev = primoEvento();
        int prima = eventi.getEventi().get(0).postiDisponibili();
        Prenotazione p = eventi.prenota("mario@test.it", new PrenotazioneRequest(ev, 3));
        assertNotNull(p.id());
        assertEquals("Mario", p.nome());
        assertEquals(prima - 3, eventi.getEventi().get(0).postiDisponibili());
        assertEquals(1, statistiche.calcola().totalePrenotazioni());
    }

    @Test
    void postiEsauritiRifiutati() {
        nuovoUtente("mario@test.it");
        assertThrows(IllegalArgumentException.class,
                () -> eventi.prenota("mario@test.it", new PrenotazioneRequest(primoEvento(), 999)));
    }

    @Test
    void annullamentoLiberaIPosti() {
        nuovoUtente("mario@test.it");
        Prenotazione p = eventi.prenota("mario@test.it", new PrenotazioneRequest(primoEvento(), 5));
        int dopo = eventi.getEventi().get(0).postiDisponibili();
        eventi.annulla(p.id(), "mario@test.it", false);
        assertEquals(dopo + 5, eventi.getEventi().get(0).postiDisponibili());
    }

    @Test
    void annullamentoAltruiNonConsentitoMaAdminPuo() {
        nuovoUtente("mario@test.it");
        nuovoUtente("anna@test.it");
        Prenotazione p = eventi.prenota("mario@test.it", new PrenotazioneRequest(primoEvento(), 2));
        assertThrows(AccessDeniedException.class, () -> eventi.annulla(p.id(), "anna@test.it", false));
        eventi.annulla(p.id(), "anna@test.it", true);
        assertTrue(eventi.tutteLePrenotazioni().isEmpty());
    }

    @Test
    void eventoConPrenotazioniNonEliminabileEPostiNonRiducibili() {
        nuovoUtente("mario@test.it");
        Evento e = eventi.getEventi().get(0);
        eventi.prenota("mario@test.it", new PrenotazioneRequest(e.id(), 10));
        assertThrows(ConflittoException.class, () -> eventi.eliminaEvento(e.id()));
        assertThrows(ConflittoException.class, () -> eventi.aggiornaEvento(e.id(),
                new EventoRequest(e.titolo(), java.time.LocalDate.parse(e.data()), 5)));
    }

    @Test
    void feedbackCollegatoAUtenteEdEvento() {
        nuovoUtente("mario@test.it");
        Feedback f = feedback.aggiungi("mario@test.it", new FeedbackRequest(primoEvento(), 4, "Bello"));
        assertEquals("Mario", f.nome());
        assertNotNull(f.eventoTitolo());
        assertEquals(1, feedback.getFeedback().size());
    }

    @Test
    void votoNonValidoRifiutato() {
        nuovoUtente("mario@test.it");
        assertThrows(IllegalArgumentException.class,
                () -> feedback.aggiungi("mario@test.it", new FeedbackRequest(null, 6, "x")));
    }

    @Test
    void emailDuplicataRifiutata() {
        nuovoUtente("mario@test.it");
        assertThrows(ConflittoException.class, () -> nuovoUtente("MARIO@test.it"));
    }

    @Test
    void ultimoAdminNonRetrocedibileNeEliminabile() {
        Utente admin = utenti.elenco().stream().filter(u -> u.ruolo().equals("ADMIN")).findFirst().orElseThrow();
        UtenteRequest r = new UtenteRequest(admin.nome(), admin.email(), "VISITATORE", null);
        assertThrows(ConflittoException.class, () -> utenti.aggiorna(admin.id(), r, "altro@test.it"));
        assertThrows(ConflittoException.class, () -> utenti.elimina(admin.id(), admin.email()));
    }

    @Test
    void statisticheAggregate() {
        nuovoUtente("mario@test.it");
        Long ev = primoEvento();
        eventi.prenota("mario@test.it", new PrenotazioneRequest(ev, 4));
        feedback.aggiungi("mario@test.it", new FeedbackRequest(ev, 5, null));
        feedback.aggiungi("mario@test.it", new FeedbackRequest(ev, 3, null));
        Statistiche s = statistiche.calcola();
        assertEquals(4, s.totalePostiPrenotati());
        assertEquals(4.0, s.votoMedio());
        assertEquals(1L, s.distribuzioneVoti().get(5));
        assertEquals(0L, s.distribuzioneVoti().get(1));
        assertEquals(1, s.prenotazioniPerGiorno().size());
        Statistiche.EventoStat es = s.eventi().stream().filter(x -> x.id().equals(ev)).findFirst().orElseThrow();
        assertEquals(4, es.postiPrenotati());
        assertEquals(2, es.numeroFeedback());
        assertTrue(es.occupazione() > 0);
    }
}
