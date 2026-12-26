USE healthymind;

CREATE TABLE IF NOT EXISTS asignacion_paciente (
    id_paciente INT PRIMARY KEY,
    id_profesional INT NOT NULL,
    fecha_asignacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    asignado_por INT NULL,
    INDEX idx_asignacion_profesional (id_profesional),
    CONSTRAINT fk_asignacion_paciente FOREIGN KEY (id_paciente)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_asignacion_profesional FOREIGN KEY (id_profesional)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_asignacion_admin FOREIGN KEY (asignado_por)
        REFERENCES usuario (id_usuario) ON DELETE SET NULL
);

INSERT IGNORE INTO asignacion_paciente (id_paciente, id_profesional)
SELECT p.id_usuario, pr.id_usuario
FROM usuario p
JOIN usuario pr ON pr.correo = 'ana@correo.com' AND pr.tipo_usuario = 'PROFESIONAL'
WHERE p.tipo_usuario = 'PACIENTE';

SELECT a.id_paciente, p.nombre AS paciente, a.id_profesional, pr.nombre AS profesional
FROM asignacion_paciente a
JOIN usuario p ON p.id_usuario = a.id_paciente
JOIN usuario pr ON pr.id_usuario = a.id_profesional;
