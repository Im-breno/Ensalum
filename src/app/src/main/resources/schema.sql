CREATE TABLE IF NOT EXISTS sala_recurso (
    sala_id INTEGER NOT NULL,
    recurso_id INTEGER NOT NULL,
    PRIMARY KEY (sala_id, recurso_id),
    CONSTRAINT fk_sala_recurso_sala
        FOREIGN KEY (sala_id) REFERENCES sala (id),
    CONSTRAINT fk_sala_recurso_recurso
        FOREIGN KEY (recurso_id) REFERENCES recurso (id)
);
