-- =====================================================
-- Proyecto: HealthyMind
-- Script completo de la base de datos (version final del software)
-- Aprendiz: Luis David Gonzalez Ortiz
-- Motor: MySQL 8.0.16 o superior (por las restricciones CHECK)
-- Este script se puede ejecutar completo varias veces:
-- borra la base de datos y la vuelve a crear desde cero (14 tablas).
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
