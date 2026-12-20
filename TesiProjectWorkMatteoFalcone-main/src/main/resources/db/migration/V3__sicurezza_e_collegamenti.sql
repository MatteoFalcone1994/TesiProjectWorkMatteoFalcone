-- Autenticazione: hash BCrypt della password (NULL = utente creato da prenotazione "ospite", non puo' accedere)
ALTER TABLE utente ADD COLUMN password VARCHAR(100) NULL;

-- Il feedback viene collegato all'utente autenticato e, facoltativamente, all'evento valutato
ALTER TABLE feedback ADD COLUMN utente_id BIGINT NULL;
ALTER TABLE feedback ADD COLUMN evento_id BIGINT NULL;
ALTER TABLE feedback ADD CONSTRAINT fk_feedback_utente FOREIGN KEY (utente_id) REFERENCES utente (id) ON DELETE SET NULL;
ALTER TABLE feedback ADD CONSTRAINT fk_feedback_evento FOREIGN KEY (evento_id) REFERENCES evento (id) ON DELETE SET NULL;

CREATE INDEX idx_feedback_evento ON feedback (evento_id);
CREATE INDEX idx_opera_categoria ON opera (categoria_id);
CREATE INDEX idx_prenotazione_utente ON prenotazione (utente_id);
