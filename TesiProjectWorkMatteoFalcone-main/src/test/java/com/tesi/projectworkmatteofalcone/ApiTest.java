package com.tesi.projectworkmatteofalcone;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Test funzionali delle API REST attraverso l'intera catena (sicurezza, validazione, service, database). */
@SpringBootTest
@Transactional
class ApiTest {

    @Autowired WebApplicationContext ctx;
    MockMvc mvc;

    RequestPostProcessor admin = httpBasic("admin@museo.it", "admin123");
    RequestPostProcessor mario = httpBasic("mario@test.it", "password1");
    RequestPostProcessor anna = httpBasic("anna@test.it", "password1");

    @BeforeEach
    void setup() throws Exception {
        mvc = MockMvcBuilders.webAppContextSetup(ctx).apply(springSecurity()).build();
        registra("Mario", "mario@test.it");
        registra("Anna", "anna@test.it");
    }

    private void registra(String nome, String email) throws Exception {
        mvc.perform(post("/api/auth/registrazione").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"" + nome + "\",\"email\":\"" + email + "\",\"password\":\"password1\"}"))
                .andExpect(status().isCreated());
    }

    private int idPrimoEvento() throws Exception {
        String json = mvc.perform(get("/api/eventi")).andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(json, "$[0].id");
    }

    private int prenota(RequestPostProcessor utente, int posti) throws Exception {
        String json = mvc.perform(post("/api/prenotazioni").with(utente).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventoId\":" + idPrimoEvento() + ",\"numeroPosti\":" + posti + "}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(json, "$.id");
    }

    // ---- accesso pubblico e autenticazione ----

    @Test
    void catalogoEEventiSonoPubblici() throws Exception {
        mvc.perform(get("/api/opere")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(6)));
        mvc.perform(get("/api/categorie")).andExpect(status().isOk());
        mvc.perform(get("/api/eventi")).andExpect(status().isOk()).andExpect(jsonPath("$[0].postiDisponibili").exists());
    }

    @Test
    void ricercaOperePerTesto() throws Exception {
        mvc.perform(get("/api/opere").param("q", "botticelli"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].titolo").value("La Primavera"));
    }

    @Test
    void risorseProtetteSenzaCredenziali() throws Exception {
        mvc.perform(get("/api/statistiche")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/feedback")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/prenotazioni/mie")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/prenotazioni").contentType(MediaType.APPLICATION_JSON)
                .content("{\"eventoId\":1,\"numeroPosti\":1}")).andExpect(status().isUnauthorized());
    }

    @Test
    void credenzialiErrateRifiutate() throws Exception {
        mvc.perform(get("/api/auth/me").with(httpBasic("mario@test.it", "sbagliata"))).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").with(mario)).andExpect(status().isOk())
                .andExpect(jsonPath("$.ruolo").value("VISITATORE")).andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void visitatoreNonPuoAmministrare() throws Exception {
        mvc.perform(get("/api/statistiche").with(mario)).andExpect(status().isForbidden());
        mvc.perform(get("/api/utenti").with(mario)).andExpect(status().isForbidden());
        mvc.perform(get("/api/prenotazioni").with(mario)).andExpect(status().isForbidden());
        mvc.perform(post("/api/opere").with(mario).contentType(MediaType.APPLICATION_JSON)
                .content("{\"titolo\":\"x\",\"autore\":\"y\",\"anno\":1900,\"categoriaId\":1}")).andExpect(status().isForbidden());
        mvc.perform(delete("/api/eventi/1").with(mario)).andExpect(status().isForbidden());
    }

    @Test
    void registrazioneConValidazioneEDuplicati() throws Exception {
        mvc.perform(post("/api/auth/registrazione").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"X\",\"email\":\"non-una-email\",\"password\":\"password1\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errore").value("Email non valida"));
        mvc.perform(post("/api/auth/registrazione").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"X\",\"email\":\"x@test.it\",\"password\":\"123\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/registrazione").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Mario\",\"email\":\"mario@test.it\",\"password\":\"password1\"}"))
                .andExpect(status().isConflict());
    }

    // ---- amministrazione catalogo ed eventi ----

    @Test
    void adminGestisceIlCatalogo() throws Exception {
        String cat = mvc.perform(post("/api/categorie").with(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Arti decorative\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int catId = com.jayway.jsonpath.JsonPath.read(cat, "$.id");
        String op = mvc.perform(post("/api/opere").with(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titolo\":\"Vaso\",\"autore\":\"Ignoto\",\"anno\":1750,\"categoriaId\":" + catId + "}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.categoria").value("Arti decorative"))
                .andReturn().getResponse().getContentAsString();
        int opId = com.jayway.jsonpath.JsonPath.read(op, "$.id");

        mvc.perform(put("/api/opere/" + opId).with(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titolo\":\"Vaso antico\",\"autore\":\"Ignoto\",\"anno\":1750,\"categoriaId\":" + catId + "}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.titolo").value("Vaso antico"));
        mvc.perform(delete("/api/categorie/" + catId).with(admin)).andExpect(status().isConflict());
        mvc.perform(delete("/api/opere/" + opId).with(admin)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/categorie/" + catId).with(admin)).andExpect(status().isNoContent());
        mvc.perform(get("/api/opere/" + opId)).andExpect(status().isNotFound());
    }

    @Test
    void validazioneOpera() throws Exception {
        mvc.perform(post("/api/opere").with(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titolo\":\"\",\"autore\":\"y\",\"anno\":1900,\"categoriaId\":1}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errore").value("Il titolo e' obbligatorio"))
                .andExpect(jsonPath("$.campi.titolo").exists());
        mvc.perform(post("/api/opere").with(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titolo\":\"t\",\"autore\":\"y\",\"anno\":1900,\"categoriaId\":99999}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void adminGestisceGliEventi() throws Exception {
        String ev = mvc.perform(post("/api/eventi").with(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titolo\":\"Conferenza\",\"data\":\"2027-03-10\",\"postiTotali\":40}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.postiDisponibili").value(40))
                .andReturn().getResponse().getContentAsString();
        int id = com.jayway.jsonpath.JsonPath.read(ev, "$.id");
        mvc.perform(put("/api/eventi/" + id).with(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titolo\":\"Conferenza 2\",\"data\":\"2027-03-11\",\"postiTotali\":50}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.postiTotali").value(50));
        mvc.perform(post("/api/eventi").with(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titolo\":\"Zero\",\"data\":\"2027-03-10\",\"postiTotali\":0}"))
                .andExpect(status().isBadRequest());
        mvc.perform(delete("/api/eventi/" + id).with(admin)).andExpect(status().isNoContent());
    }

    // ---- prenotazioni ----

    @Test
    void prenotazioneUsaLUtenteAutenticato() throws Exception {
        int prima = com.jayway.jsonpath.JsonPath.read(
                mvc.perform(get("/api/eventi")).andReturn().getResponse().getContentAsString(), "$[0].postiDisponibili");
        prenota(mario, 3);
        mvc.perform(get("/api/eventi")).andExpect(jsonPath("$[0].postiDisponibili").value(prima - 3));
        mvc.perform(get("/api/prenotazioni/mie").with(mario)).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email").value("mario@test.it"));
        mvc.perform(get("/api/prenotazioni/mie").with(anna)).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void prenotazioneOltreLaDisponibilitaRifiutata() throws Exception {
        mvc.perform(post("/api/prenotazioni").with(mario).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventoId\":" + idPrimoEvento() + ",\"numeroPosti\":999}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errore", startsWith("Posti non disponibili")));
        mvc.perform(post("/api/prenotazioni").with(mario).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventoId\":" + idPrimoEvento() + ",\"numeroPosti\":0}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/prenotazioni").with(mario).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventoId\":99999,\"numeroPosti\":1}")).andExpect(status().isNotFound());
    }

    @Test
    void annullamentoSoloDelProprietarioOAdmin() throws Exception {
        int id = prenota(mario, 2);
        mvc.perform(delete("/api/prenotazioni/" + id).with(anna)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/prenotazioni/" + id).with(mario)).andExpect(status().isNoContent());
        int id2 = prenota(mario, 2);
        mvc.perform(delete("/api/prenotazioni/" + id2).with(admin)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/prenotazioni/" + id2).with(admin)).andExpect(status().isNotFound());
    }

    @Test
    void adminVedeTutteLePrenotazioni() throws Exception {
        prenota(mario, 1);
        prenota(anna, 1);
        mvc.perform(get("/api/prenotazioni").with(admin)).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));
    }

    // ---- feedback, utenti, dashboard ----

    @Test
    void feedbackSoloDaAutenticatiELeggibileSoloDaAdmin() throws Exception {
        mvc.perform(post("/api/feedback").contentType(MediaType.APPLICATION_JSON).content("{\"voto\":5}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/feedback").with(mario).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"voto\":6,\"commento\":\"x\"}")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errore").value("Il voto deve essere tra 1 e 5"));
        mvc.perform(post("/api/feedback").with(mario).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"voto\":5,\"commento\":\"Ottimo\",\"eventoId\":" + idPrimoEvento() + "}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.nome").value("Mario"));
        mvc.perform(get("/api/feedback").with(mario)).andExpect(status().isForbidden());
        mvc.perform(get("/api/feedback").with(admin)).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void adminGestisceGliUtenti() throws Exception {
        String lista = mvc.perform(get("/api/utenti").with(admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].password").doesNotExist()).andReturn().getResponse().getContentAsString();
        java.util.List<Integer> ids = com.jayway.jsonpath.JsonPath.read(lista, "$[?(@.email=='mario@test.it')].id");
        int marioId = ids.get(0);
        mvc.perform(put("/api/utenti/" + marioId).with(admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Mario Rossi\",\"email\":\"mario@test.it\",\"ruolo\":\"ADMIN\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ruolo").value("ADMIN"));
        mvc.perform(get("/api/statistiche").with(mario)).andExpect(status().isOk());
        mvc.perform(delete("/api/utenti/" + marioId).with(admin)).andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/me").with(mario)).andExpect(status().isUnauthorized());
    }

    @Test
    void adminNonPuoEliminareSeStesso() throws Exception {
        String me = mvc.perform(get("/api/auth/me").with(admin)).andReturn().getResponse().getContentAsString();
        int id = com.jayway.jsonpath.JsonPath.read(me, "$.id");
        mvc.perform(delete("/api/utenti/" + id).with(admin)).andExpect(status().isConflict());
    }

    @Test
    void dashboardRestituisceIndicatoriAggregati() throws Exception {
        prenota(mario, 4);
        mvc.perform(post("/api/feedback").with(mario).contentType(MediaType.APPLICATION_JSON)
                .content("{\"voto\":4,\"eventoId\":" + idPrimoEvento() + "}")).andExpect(status().isCreated());
        mvc.perform(get("/api/statistiche").with(admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalePostiPrenotati").value(4))
                .andExpect(jsonPath("$.votoMedio").value(4.0))
                .andExpect(jsonPath("$.eventi", hasSize(3)))
                .andExpect(jsonPath("$.distribuzioneVoti.4").value(1))
                .andExpect(jsonPath("$.prenotazioniPerGiorno", hasSize(1)));
    }
}
