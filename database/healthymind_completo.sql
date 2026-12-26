-- =====================================================
-- Proyecto: HealthyMind
-- Script completo de la base de datos (version final del software)
-- Aprendiz: Luis David Gonzalez Ortiz
-- Motor: MySQL 8.0.16 o superior (por las restricciones CHECK)
-- Este script se puede ejecutar completo varias veces:
-- borra la base de datos y la vuelve a crear desde cero (20 tablas).
-- Cuentas de prueba: admin@correo.com / Admin123, ana@correo.com y carlos@correo.com / Clave123
-- =====================================================

DROP DATABASE IF EXISTS healthymind;
CREATE DATABASE healthymind;
USE healthymind;

-- =====================================================
-- 1. TABLAS INDEPENDIENTES
-- =====================================================

CREATE TABLE rango (
    id_rango INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    nivel INT NOT NULL,
    CONSTRAINT chk_rango_nivel CHECK (nivel > 0)
);

CREATE TABLE categoria (
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(255)
);

CREATE TABLE logro (
    id_logro INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(255),
    criterio VARCHAR(255)
);

-- =====================================================
-- 2. USUARIO
-- =====================================================

CREATE TABLE usuario (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    edad INT NOT NULL,
    correo VARCHAR(150) NOT NULL UNIQUE,
    contrasena VARCHAR(255) NOT NULL,
    nacionalidad VARCHAR(50),
    telefono VARCHAR(20),
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    tipo_usuario VARCHAR(30) NOT NULL,
    categoria_edad VARCHAR(20) NOT NULL DEFAULT 'ADULTO',
    id_rango INT,
    CONSTRAINT chk_usuario_edad CHECK (edad BETWEEN 1 AND 120),
    CONSTRAINT chk_usuario_categoria CHECK (categoria_edad IN ('JOVEN', 'ADULTO', 'ADULTO_MAYOR')),
    CONSTRAINT chk_usuario_tipo
        CHECK (tipo_usuario IN ('PACIENTE', 'ADMINISTRADOR', 'PROFESIONAL')),
    CONSTRAINT fk_usuario_rango FOREIGN KEY (id_rango)
        REFERENCES rango (id_rango) ON DELETE SET NULL
);

-- =====================================================
-- 3. TABLAS QUE DEPENDEN DE USUARIO
-- =====================================================

CREATE TABLE pqr (
    id_pqr INT AUTO_INCREMENT PRIMARY KEY,
    tipo VARCHAR(30) NOT NULL,
    descripcion TEXT NOT NULL,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE',
    id_usuario INT NOT NULL,
    CONSTRAINT chk_pqr_estado
        CHECK (estado IN ('PENDIENTE', 'EN_PROCESO', 'RESUELTO')),
    CONSTRAINT fk_pqr_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE
);

CREATE TABLE notificacion (
    id_notificacion INT AUTO_INCREMENT PRIMARY KEY,
    mensaje VARCHAR(255) NOT NULL,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    leida BOOLEAN NOT NULL DEFAULT FALSE,
    id_usuario INT NOT NULL,
    CONSTRAINT fk_notificacion_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE
);

CREATE TABLE foro (
    id_foro INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    descripcion TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(30) NOT NULL DEFAULT 'ABIERTO',
    id_usuario INT NOT NULL,
    CONSTRAINT chk_foro_estado CHECK (estado IN ('ABIERTO', 'CERRADO')),
    CONSTRAINT fk_foro_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE
);

CREATE TABLE comentario (
    id_comentario INT AUTO_INCREMENT PRIMARY KEY,
    contenido TEXT NOT NULL,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    id_usuario INT NOT NULL,
    id_foro INT NOT NULL,
    CONSTRAINT fk_comentario_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_comentario_foro FOREIGN KEY (id_foro)
        REFERENCES foro (id_foro) ON DELETE CASCADE
);

-- =====================================================
-- 4. ACTIVIDADES
-- =====================================================

CREATE TABLE actividad (
    id_actividad INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    descripcion TEXT,
    fecha_publicacion DATE,
    tiempo FLOAT,
    estado VARCHAR(30) NOT NULL DEFAULT 'ACTIVA',
    id_categoria INT NOT NULL,
    CONSTRAINT chk_actividad_tiempo CHECK (tiempo > 0),
    CONSTRAINT chk_actividad_estado CHECK (estado IN ('ACTIVA', 'INACTIVA')),
    CONSTRAINT fk_actividad_categoria FOREIGN KEY (id_categoria)
        REFERENCES categoria (id_categoria)
);

CREATE TABLE usuario_actividad (
    id_usuario_actividad INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_actividad INT NOT NULL,
    estado VARCHAR(30) NOT NULL DEFAULT 'EN_PROGRESO',
    resultado VARCHAR(100),
    CONSTRAINT uq_usuario_actividad UNIQUE (id_usuario, id_actividad),
    CONSTRAINT chk_ua_estado CHECK (estado IN ('EN_PROGRESO', 'COMPLETADA')),
    CONSTRAINT fk_ua_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_ua_actividad FOREIGN KEY (id_actividad)
        REFERENCES actividad (id_actividad) ON DELETE CASCADE
);

-- =====================================================
-- 5. LOGROS
-- =====================================================

CREATE TABLE usuario_logro (
    id_usuario_logro INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_logro INT NOT NULL,
    fecha_desbloqueo TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_usuario_logro UNIQUE (id_usuario, id_logro),
    CONSTRAINT fk_ul_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_ul_logro FOREIGN KEY (id_logro)
        REFERENCES logro (id_logro) ON DELETE CASCADE
);

-- =====================================================
-- 5B. SESIONES DE JUEGO Y RETROALIMENTACION
-- =====================================================

CREATE TABLE sesion_juego (
    id_sesion INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_actividad INT NOT NULL,
    puntaje INT NOT NULL,
    duracion_seg INT NOT NULL,
    detalle VARCHAR(120),
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_sesion_puntaje CHECK (puntaje >= 0),
    CONSTRAINT chk_sesion_duracion CHECK (duracion_seg > 0),
    CONSTRAINT fk_sesion_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_sesion_actividad FOREIGN KEY (id_actividad)
        REFERENCES actividad (id_actividad) ON DELETE CASCADE
);

CREATE TABLE retroalimentacion (
    id_retroalimentacion INT AUTO_INCREMENT PRIMARY KEY,
    id_profesional INT NOT NULL,
    id_paciente INT NOT NULL,
    id_sesion INT NULL,
    mensaje VARCHAR(1000) NOT NULL,
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_retro_profesional FOREIGN KEY (id_profesional)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_retro_paciente FOREIGN KEY (id_paciente)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_retro_sesion FOREIGN KEY (id_sesion)
        REFERENCES sesion_juego (id_sesion) ON DELETE SET NULL
);

CREATE TABLE recuperacion_clave (
    id_recuperacion INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    token_hash CHAR(64) NOT NULL UNIQUE,
    expira TIMESTAMP NOT NULL,
    usado BOOLEAN NOT NULL DEFAULT FALSE,
    creado TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_recuperacion_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE
);

-- =====================================================
-- 5C. CONSULTAS ENTRE PACIENTE Y PROFESIONAL
-- =====================================================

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

-- =====================================================
-- 5E. ASIGNACION DE PACIENTES A PROFESIONALES
-- =====================================================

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

-- =====================================================
-- 5D. EVALUACIONES (PHQ-9, GAD-7 y ROSENBERG)
-- =====================================================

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
    CONSTRAINT uq_respuesta_pregunta UNIQUE (id_resultado, id_pregunta),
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

-- =====================================================
-- 6. DATOS DE PRUEBA
-- =====================================================

INSERT INTO rango (nombre, nivel) VALUES
    ('Principiante', 1),
    ('Intermedio', 2),
    ('Avanzado', 3);

INSERT INTO categoria (nombre, descripcion) VALUES
    ('Memoria', 'Juegos para ejercitar la memoria'),
    ('Relajacion', 'Actividades para reducir el estres'),
    ('Concentracion', 'Ejercicios para mejorar el enfoque');

INSERT INTO logro (nombre, descripcion, criterio) VALUES
    ('Primer paso', 'Completaste tu primera sesion de juego', 'Terminar 1 sesion'),
    ('Constancia', 'Jugaste 3 dias seguidos', 'Racha de 3 dias'),
    ('Mente agil', 'Lograste 800 puntos o mas en Memoria de parejas', 'Puntaje >= 800 en memoria'),
    ('Respira hondo', 'Completaste 3 ciclos o mas de respiracion', '3 ciclos en una sesion'),
    ('Superacion', 'Superaste tu mejor puntaje anterior', 'Mejorar tu record'),
    ('Explorador', 'Probaste los dos juegos', 'Jugar memoria y respiracion');

INSERT INTO usuario (nombre, edad, correo, contrasena, nacionalidad, telefono, tipo_usuario, categoria_edad, id_rango) VALUES
    ('Carlos Ramirez', 25, 'carlos@correo.com', 'pbkdf2_sha256$600000$0f8XGdDA74bCU8OUkbACeQ$zE71WHhgVy51X4YtM11Har3rTVCN/7dqvc34dLWsyS8', 'Colombiana', '3001234567', 'PACIENTE', 'JOVEN', 1),
    ('Ana Torres', 32, 'ana@correo.com', 'pbkdf2_sha256$600000$E1lOHDqia0xPM2E2UDmjUw$79JadOnbr3DAnIJAzc8V0n3amxDnPzsJ4UjR/5t53fA', 'Colombiana', '3109876543', 'PROFESIONAL', 'ADULTO', 3),
    ('Admin Healthy', 40, 'admin@correo.com', 'pbkdf2_sha256$600000$YGbGfHT+JFO+nMlawmrawA$rQQufYL3EDm29ZlLbnYlJyVNJSlFgCU2UECUSOSIYEQ', 'Colombiana', '3205550000', 'ADMINISTRADOR', 'ADULTO', 3);

INSERT INTO actividad (titulo, descripcion, fecha_publicacion, tiempo, id_categoria) VALUES
    ('Memoria de parejas', 'Encuentra las parejas de cartas', CURDATE(), 5, 1),
    ('Respiracion guiada', 'Ejercicio de respiracion de 3 minutos', CURDATE(), 3, 2),
    ('Estiramiento suave', 'Movimientos lentos para soltar la tension del cuerpo', CURDATE(), 6, 2),
    ('Diario de gratitud', 'Escribe tres cosas buenas que te pasaron hoy', CURDATE(), 4, 2),
    ('Secuencia de numeros', 'Repite la secuencia para entrenar tu memoria', CURDATE(), 5, 1);

INSERT INTO foro (titulo, descripcion, id_usuario) VALUES
    ('Manejo del estres', 'Consejos para manejar el estres del dia a dia', 2);

INSERT INTO comentario (contenido, id_usuario, id_foro) VALUES
    ('Gracias por los consejos, me sirvieron mucho', 1, 1);

INSERT INTO pqr (tipo, descripcion, id_usuario) VALUES
    ('PETICION', 'Quiero actualizar mi correo electronico', 1);

INSERT INTO notificacion (mensaje, id_usuario) VALUES
    ('Bienvenido a HealthyMind', 1);

INSERT INTO asignacion_paciente (id_paciente, id_profesional) VALUES (1, 2);

-- =====================================================
-- 7. VERIFICACION
-- =====================================================

SHOW TABLES;

SELECT TABLE_NAME, CONSTRAINT_NAME, CONSTRAINT_TYPE
FROM information_schema.TABLE_CONSTRAINTS
WHERE TABLE_SCHEMA = 'healthymind'
ORDER BY TABLE_NAME, CONSTRAINT_TYPE;

SELECT u.nombre, u.tipo_usuario, r.nombre AS rango
FROM usuario u
LEFT JOIN rango r ON u.id_rango = r.id_rango;
