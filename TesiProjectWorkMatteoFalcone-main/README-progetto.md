# Museo Digitale - prototipo

Piattaforma per un museo: catalogo opere (con ricerca e gestione), eventi con prenotazione e annullamento,
feedback, gestione utenti con ruoli, dashboard di indicatori. I dati sono salvati su MySQL.

## Avvio
Database MySQL (Docker) - porta 3306:

    docker compose up -d

Backend (Java 23, Gradle) - porta 8080, dalla cartella principale:

    ./gradlew bootRun

In alternativa, senza Docker (database H2 in memoria, dati volatili):

    ./gradlew bootRunH2

Lo schema e i dati iniziali vengono creati da Flyway (src/main/resources/db/migration).

Frontend (Node 18+) - porta 4200:

    cd frontend
    npm install
    npm start

Aprire http://localhost:4200

## Credenziali
- Amministratore: `admin@museo.it` / `admin123` (modificabile con la proprieta' `museo.admin.password`)
- Visitatore: registrazione dalla pagina "Accedi"

## Sicurezza
Autenticazione HTTP Basic stateless (password con hash BCrypt), ruoli `VISITATORE` e `ADMIN`.
Pubblici: lettura di opere, categorie, eventi e registrazione. Autenticati: prenotazioni e feedback.
Solo ADMIN: scrittura su catalogo ed eventi, tutte le prenotazioni, feedback, utenti, dashboard.

## API
Documentazione interattiva (Swagger UI): http://localhost:8080/swagger-ui/index.html

| Metodo | Endpoint | Accesso |
|---|---|---|
| POST | /api/auth/registrazione | pubblico |
| GET | /api/auth/me | autenticato |
| GET | /api/opere?categoriaId=&q= , /api/opere/{id} | pubblico |
| POST, PUT, DELETE | /api/opere, /api/opere/{id} | ADMIN |
| GET | /api/categorie | pubblico |
| POST, PUT, DELETE | /api/categorie, /api/categorie/{id} | ADMIN |
| GET | /api/eventi | pubblico |
| POST, PUT, DELETE | /api/eventi, /api/eventi/{id} | ADMIN |
| POST | /api/prenotazioni | autenticato |
| GET | /api/prenotazioni/mie | autenticato |
| GET | /api/prenotazioni | ADMIN |
| DELETE | /api/prenotazioni/{id} | proprietario o ADMIN |
| POST | /api/feedback | autenticato |
| GET | /api/feedback | ADMIN |
| GET, POST, PUT, DELETE | /api/utenti, /api/utenti/{id} | ADMIN |
| GET | /api/statistiche | ADMIN |

## Test
    ./gradlew test

34 test (service, API con sicurezza, concorrenza) su H2 in modalita' MySQL, senza Docker.
