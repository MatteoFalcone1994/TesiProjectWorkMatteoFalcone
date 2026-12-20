CREATE TABLE utente (
    id    BIGINT       NOT NULL AUTO_INCREMENT,
    nome  VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    ruolo VARCHAR(20)  NOT NULL DEFAULT 'VISITATORE',
    PRIMARY KEY (id),
    CONSTRAINT uq_utente_email UNIQUE (email),
    CONSTRAINT ck_utente_ruolo CHECK (ruolo IN ('VISITATORE', 'ADMIN'))
) ENGINE = InnoDB;

CREATE TABLE categoria (
    id   BIGINT       NOT NULL AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_categoria_nome UNIQUE (nome)
) ENGINE = InnoDB;

CREATE TABLE opera (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    titolo       VARCHAR(200) NOT NULL,
    autore       VARCHAR(150) NOT NULL,
    anno         INT          NOT NULL,
    descrizione  TEXT,
    categoria_id BIGINT       NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_opera_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id)
) ENGINE = InnoDB;

CREATE TABLE evento (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    titolo      VARCHAR(200) NOT NULL,
    data_evento DATE         NOT NULL,
    posti_totali INT         NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_evento_posti CHECK (posti_totali > 0)
) ENGINE = InnoDB;

CREATE TABLE prenotazione (
    id           BIGINT    NOT NULL AUTO_INCREMENT,
    evento_id    BIGINT    NOT NULL,
    utente_id    BIGINT    NOT NULL,
    numero_posti INT       NOT NULL,
    creata_il    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_prenotazione_evento FOREIGN KEY (evento_id) REFERENCES evento (id),
    CONSTRAINT fk_prenotazione_utente FOREIGN KEY (utente_id) REFERENCES utente (id),
    CONSTRAINT ck_prenotazione_posti CHECK (numero_posti > 0)
) ENGINE = InnoDB;

CREATE INDEX idx_prenotazione_evento ON prenotazione (evento_id);

CREATE TABLE feedback (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    nome      VARCHAR(100) NOT NULL,
    voto      INT          NOT NULL,
    commento  TEXT,
    creato_il TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT ck_feedback_voto CHECK (voto BETWEEN 1 AND 5)
) ENGINE = InnoDB;
