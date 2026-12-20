INSERT INTO categoria (nome) VALUES ('Scultura'), ('Fotografia');

INSERT INTO opera (titolo, autore, anno, descrizione, categoria_id) VALUES
    ('David', 'Michelangelo Buonarroti', 1504, 'Scultura monumentale in marmo.',
        (SELECT id FROM categoria WHERE nome = 'Scultura')),
    ('Perseo con la testa di Medusa', 'Benvenuto Cellini', 1554, 'Statua in bronzo.',
        (SELECT id FROM categoria WHERE nome = 'Scultura')),
    ('Firenze dopo l''alluvione', 'Autore ignoto', 1966, 'Fotografia d''archivio.',
        (SELECT id FROM categoria WHERE nome = 'Fotografia'));

INSERT INTO evento (titolo, data_evento, posti_totali) VALUES
    ('Mostra fotografica: Firenze 1966', '2027-01-20', 30);
