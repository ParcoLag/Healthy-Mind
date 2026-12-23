USE healthymind;

CREATE TABLE IF NOT EXISTS evaluacion_test (
    id_test INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(300) NOT NULL,
    instrucciones VARCHAR(300) NOT NULL,
    fuente VARCHAR(250) NOT NULL
);

CREATE TABLE IF NOT EXISTS evaluacion_pregunta (
    id_pregunta INT AUTO_INCREMENT PRIMARY KEY,
    id_test INT NOT NULL,
    orden INT NOT NULL,
    texto VARCHAR(300) NOT NULL,
    inversa BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uq_pregunta_orden UNIQUE (id_test, orden),
    CONSTRAINT fk_pregunta_test FOREIGN KEY (id_test)
        REFERENCES evaluacion_test (id_test) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS evaluacion_opcion (
    id_opcion INT AUTO_INCREMENT PRIMARY KEY,
    id_test INT NOT NULL,
    valor INT NOT NULL,
    texto VARCHAR(100) NOT NULL,
    CONSTRAINT uq_opcion_valor UNIQUE (id_test, valor),
    CONSTRAINT fk_opcion_test FOREIGN KEY (id_test)
        REFERENCES evaluacion_test (id_test) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS evaluacion_resultado (
    id_resultado INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_test INT NOT NULL,
    puntaje INT NOT NULL,
    puntaje_max INT NOT NULL,
    nivel VARCHAR(40) NOT NULL,
    alerta BOOLEAN NOT NULL DEFAULT FALSE,
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_resultado_usuario (id_usuario, fecha),
    CONSTRAINT fk_resultado_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_resultado_test FOREIGN KEY (id_test)
        REFERENCES evaluacion_test (id_test) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS evaluacion_respuesta (
    id_respuesta INT AUTO_INCREMENT PRIMARY KEY,
    id_resultado INT NOT NULL,
    id_pregunta INT NOT NULL,
    valor INT NOT NULL,
    CONSTRAINT fk_respuesta_resultado FOREIGN KEY (id_resultado)
        REFERENCES evaluacion_resultado (id_resultado) ON DELETE CASCADE,
    CONSTRAINT fk_respuesta_pregunta FOREIGN KEY (id_pregunta)
        REFERENCES evaluacion_pregunta (id_pregunta) ON DELETE CASCADE
);

INSERT IGNORE INTO evaluacion_test (codigo, nombre, descripcion, instrucciones, fuente) VALUES
('PHQ9', 'Estado de ánimo (PHQ-9)', 'Cuestionario de 9 preguntas sobre síntomas de tristeza o depresión durante las últimas 2 semanas.',
 'Durante las últimas 2 semanas, ¿con qué frecuencia te han molestado los siguientes problemas?',
 'Kroenke, Spitzer y Williams (2001). Cuestionario sobre la salud del paciente PHQ-9. De uso libre.'),
('GAD7', 'Ansiedad (GAD-7)', 'Cuestionario de 7 preguntas sobre síntomas de ansiedad durante las últimas 2 semanas.',
 'Durante las últimas 2 semanas, ¿con qué frecuencia te han molestado los siguientes problemas?',
 'Spitzer, Kroenke, Williams y Löwe (2006). Escala de trastorno de ansiedad generalizada GAD-7. De uso libre.'),
('ROSENBERG', 'Autoestima (Rosenberg)', 'Escala de 10 afirmaciones sobre cómo te valoras a ti mismo.',
 'Indica qué tan de acuerdo estás con cada afirmación.',
 'Rosenberg (1965). Escala de autoestima. Versión en español de Atienza, Balaguer y García-Merita (2000).');

INSERT IGNORE INTO evaluacion_opcion (id_test, valor, texto)
SELECT t.id_test, v.valor, v.texto FROM evaluacion_test t
JOIN (SELECT 0 AS valor, 'Nunca' AS texto UNION ALL SELECT 1, 'Varios días'
      UNION ALL SELECT 2, 'Más de la mitad de los días' UNION ALL SELECT 3, 'Casi todos los días') v
WHERE t.codigo IN ('PHQ9', 'GAD7');

INSERT IGNORE INTO evaluacion_opcion (id_test, valor, texto)
SELECT t.id_test, v.valor, v.texto FROM evaluacion_test t
JOIN (SELECT 1 AS valor, 'Muy en desacuerdo' AS texto UNION ALL SELECT 2, 'En desacuerdo'
      UNION ALL SELECT 3, 'De acuerdo' UNION ALL SELECT 4, 'Muy de acuerdo') v
WHERE t.codigo = 'ROSENBERG';

INSERT IGNORE INTO evaluacion_pregunta (id_test, orden, texto, inversa)
SELECT t.id_test, v.orden, v.texto, FALSE FROM evaluacion_test t
JOIN (SELECT 1 AS orden, 'Poco interés o placer en hacer las cosas' AS texto
 UNION ALL SELECT 2, 'Sentirte decaído(a), deprimido(a) o sin esperanzas'
 UNION ALL SELECT 3, 'Dificultad para quedarte dormido(a) o permanecer dormido(a), o dormir demasiado'
 UNION ALL SELECT 4, 'Sentirte cansado(a) o con poca energía'
 UNION ALL SELECT 5, 'Poco apetito o comer en exceso'
 UNION ALL SELECT 6, 'Sentirte mal contigo mismo(a), o sentir que eres un fracaso o que has quedado mal contigo o con tu familia'
 UNION ALL SELECT 7, 'Dificultad para concentrarte en cosas como leer o ver televisión'
 UNION ALL SELECT 8, 'Moverte o hablar tan lento que otras personas podrían notarlo, o lo contrario: estar tan inquieto(a) que te mueves mucho más de lo normal'
 UNION ALL SELECT 9, 'Pensamientos de que estarías mejor muerto(a) o de hacerte daño de alguna manera') v
WHERE t.codigo = 'PHQ9';

INSERT IGNORE INTO evaluacion_pregunta (id_test, orden, texto, inversa)
SELECT t.id_test, v.orden, v.texto, FALSE FROM evaluacion_test t
JOIN (SELECT 1 AS orden, 'Sentirte nervioso(a), intranquilo(a) o con los nervios de punta' AS texto
 UNION ALL SELECT 2, 'No poder dejar de preocuparte o no poder controlar la preocupación'
 UNION ALL SELECT 3, 'Preocuparte demasiado por diferentes cosas'
 UNION ALL SELECT 4, 'Dificultad para relajarte'
 UNION ALL SELECT 5, 'Estar tan inquieto(a) que es difícil permanecer sentado(a) tranquilamente'
 UNION ALL SELECT 6, 'Molestarte o ponerte irritable con facilidad'
 UNION ALL SELECT 7, 'Sentir miedo, como si algo terrible pudiera pasar') v
WHERE t.codigo = 'GAD7';

INSERT IGNORE INTO evaluacion_pregunta (id_test, orden, texto, inversa)
SELECT t.id_test, v.orden, v.texto, v.inversa FROM evaluacion_test t
JOIN (SELECT 1 AS orden, 'Siento que soy una persona digna de aprecio, al menos en igual medida que los demás' AS texto, FALSE AS inversa
 UNION ALL SELECT 2, 'Estoy convencido(a) de que tengo buenas cualidades', FALSE
 UNION ALL SELECT 3, 'Soy capaz de hacer las cosas tan bien como la mayoría de la gente', FALSE
 UNION ALL SELECT 4, 'Tengo una actitud positiva hacia mí mismo(a)', FALSE
 UNION ALL SELECT 5, 'En general estoy satisfecho(a) conmigo mismo(a)', FALSE
 UNION ALL SELECT 6, 'Siento que no tengo mucho de lo que estar orgulloso(a)', TRUE
 UNION ALL SELECT 7, 'En general, me inclino a pensar que soy un(a) fracasado(a)', TRUE
 UNION ALL SELECT 8, 'Me gustaría poder sentir más respeto por mí mismo(a)', TRUE
 UNION ALL SELECT 9, 'Hay veces que realmente pienso que soy un(a) inútil', TRUE
 UNION ALL SELECT 10, 'A veces creo que no soy buena persona', TRUE) v
WHERE t.codigo = 'ROSENBERG';
