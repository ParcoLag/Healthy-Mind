USE healthymind;

ALTER TABLE asignacion_paciente
    ADD COLUMN asignado_por INT NULL AFTER fecha_asignacion,
    ADD CONSTRAINT fk_asignacion_admin FOREIGN KEY (asignado_por)
        REFERENCES usuario (id_usuario) ON DELETE SET NULL;

DESCRIBE asignacion_paciente;
