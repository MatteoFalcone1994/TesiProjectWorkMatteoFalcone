INSERT INTO categoria (id, nome) VALUES (1, 'Pittura');

INSERT INTO opera (titolo, autore, anno, descrizione, categoria_id) VALUES
    ('La Primavera', 'Sandro Botticelli', 1482, 'Allegoria della primavera.', 1),
    ('Annunciazione', 'Leonardo da Vinci', 1472, 'Dipinto giovanile di Leonardo.', 1),
    ('Tondo Doni', 'Michelangelo Buonarroti', 1507, 'Sacra famiglia su tavola.', 1);

INSERT INTO evento (titolo, data_evento, posti_totali) VALUES
    ('Visita guidata serale', '2026-12-05', 20),
    ('Laboratorio per bambini', '2026-12-12', 15);

INSERT INTO utente (nome, email, ruolo) VALUES ('Amministratore', 'admin@museo.it', 'ADMIN');
