package com.tesi.projectworkmatteofalcone;

import com.tesi.projectworkmatteofalcone.model.*;
import com.tesi.projectworkmatteofalcone.service.EventoService;
import com.tesi.projectworkmatteofalcone.service.UtenteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Verifica che il lock pessimistico impedisca l'overbooking con richieste concorrenti (transazioni reali). */
@SpringBootTest
class ConcorrenzaTest {

    @Autowired EventoService eventi;
    @Autowired UtenteService utenti;

    @Test
    void richiesteConcorrentiNonSuperanoIPostiTotali() throws Exception {
        String email = "concorrenza@test.it";
        utenti.registra(new RegistrazioneRequest("Concorrente", email, "password1"));
        Evento ev = eventi.creaEvento(new EventoRequest("Evento concorrenza", LocalDate.now().plusDays(5), 10));
        int richieste = 20;
        ExecutorService pool = Executors.newFixedThreadPool(8);
        AtomicInteger riuscite = new AtomicInteger();
        try {
            List<Future<?>> futuri = new ArrayList<>();
            for (int i = 0; i < richieste; i++) {
                futuri.add(pool.submit(() -> {
                    try {
                        eventi.prenota(email, new PrenotazioneRequest(ev.id(), 1));
                        riuscite.incrementAndGet();
                    } catch (IllegalArgumentException esaurito) {
                        // atteso: posti terminati
                    }
                }));
            }
            for (Future<?> f : futuri) {
                f.get(30, TimeUnit.SECONDS);
            }
            assertEquals(10, riuscite.get());
            Evento dopo = eventi.getEventi().stream().filter(e -> e.id().equals(ev.id())).findFirst().orElseThrow();
            assertEquals(0, dopo.postiDisponibili());
        } finally {
            pool.shutdownNow();
            eventi.tutteLePrenotazioni().stream().filter(p -> p.email().equals(email))
                    .forEach(p -> eventi.annulla(p.id(), email, true));
            eventi.eliminaEvento(ev.id());
            utenti.elenco().stream().filter(u -> u.email().equals(email)).forEach(u -> utenti.elimina(u.id(), "admin@museo.it"));
        }
    }
}
