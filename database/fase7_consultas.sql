USE healthymind;

CREATE TABLE IF NOT EXISTS consulta_mensaje (
    id_mensaje INT AUTO_INCREMENT PRIMARY KEY,
    id_paciente INT NOT NULL,
    id_autor INT NOT NULL,
    mensaje VARCHAR(1000) NOT NULL,
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    leido BOOLEAN NOT NULL DEFAULT FALSE,
    INDEX idx_consulta_paciente (id_paciente, fecha),
    CONSTRAINT chk_consulta_mensaje CHECK (CHAR_LENGTH(TRIM(mensaje)) >= 2),
    CONSTRAINT fk_consulta_paciente FOREIGN KEY (id_paciente)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_consulta_autor FOREIGN KEY (id_autor)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE
);
