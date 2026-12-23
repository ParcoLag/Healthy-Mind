-- =====================================================
-- Proyecto: HealthyMind
-- Fase 9: restricciones UNIQUE para una base de datos que ya existe
-- Evita filas repetidas en usuario_actividad (usuario y actividad)
-- y en evaluacion_respuesta (resultado y pregunta).
-- Antes de agregarlas se revisa que no haya repetidos: si alguna
-- consulta de revision devuelve filas, hay que corregirlas primero.
-- Las bases creadas con healthymind_completo.sql ya las incluyen.
-- =====================================================

USE healthymind;

SELECT id_usuario, id_actividad, COUNT(*) AS veces
FROM usuario_actividad
GROUP BY id_usuario, id_actividad
HAVING COUNT(*) > 1;

SELECT id_resultado, id_pregunta, COUNT(*) AS veces
FROM evaluacion_respuesta
GROUP BY id_resultado, id_pregunta
HAVING COUNT(*) > 1;

ALTER TABLE usuario_actividad
    ADD CONSTRAINT uq_usuario_actividad UNIQUE (id_usuario, id_actividad);

ALTER TABLE evaluacion_respuesta
    ADD CONSTRAINT uq_respuesta_pregunta UNIQUE (id_resultado, id_pregunta);

SELECT TABLE_NAME, CONSTRAINT_NAME
FROM information_schema.TABLE_CONSTRAINTS
WHERE TABLE_SCHEMA = 'healthymind' AND CONSTRAINT_NAME IN ('uq_usuario_actividad', 'uq_respuesta_pregunta');
