USE healthymind;

SELECT 'Foros sin autor' AS verificacion, COUNT(*) AS filas
FROM foro f LEFT JOIN usuario u ON u.id_usuario = f.id_usuario
WHERE u.id_usuario IS NULL
UNION ALL
SELECT 'Comentarios sin foro', COUNT(*)
FROM comentario c LEFT JOIN foro f ON f.id_foro = c.id_foro
WHERE f.id_foro IS NULL
UNION ALL
SELECT 'Comentarios sin autor', COUNT(*)
FROM comentario c LEFT JOIN usuario u ON u.id_usuario = c.id_usuario
WHERE u.id_usuario IS NULL
UNION ALL
SELECT 'Mensajes de consulta sin paciente', COUNT(*)
FROM consulta_mensaje m LEFT JOIN usuario u ON u.id_usuario = m.id_paciente
WHERE u.id_usuario IS NULL
UNION ALL
SELECT 'Mensajes de consulta sin autor', COUNT(*)
FROM consulta_mensaje m LEFT JOIN usuario u ON u.id_usuario = m.id_autor
WHERE u.id_usuario IS NULL
UNION ALL
SELECT 'Asignaciones con paciente que no es PACIENTE', COUNT(*)
FROM asignacion_paciente a JOIN usuario u ON u.id_usuario = a.id_paciente
WHERE u.tipo_usuario <> 'PACIENTE'
UNION ALL
SELECT 'Asignaciones con profesional que no es PROFESIONAL', COUNT(*)
FROM asignacion_paciente a JOIN usuario u ON u.id_usuario = a.id_profesional
WHERE u.tipo_usuario <> 'PROFESIONAL'
UNION ALL
SELECT 'Retroalimentaciones de un profesional a un paciente no asignado', COUNT(*)
FROM retroalimentacion r
LEFT JOIN asignacion_paciente a ON a.id_paciente = r.id_paciente AND a.id_profesional = r.id_profesional
WHERE a.id_paciente IS NULL;

SELECT TABLE_NAME, CONSTRAINT_NAME, REFERENCED_TABLE_NAME, DELETE_RULE
FROM information_schema.REFERENTIAL_CONSTRAINTS
WHERE CONSTRAINT_SCHEMA = 'healthymind'
  AND TABLE_NAME IN ('foro', 'comentario', 'consulta_mensaje', 'asignacion_paciente', 'retroalimentacion')
ORDER BY TABLE_NAME, CONSTRAINT_NAME;
