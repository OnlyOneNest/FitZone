DROP DATABASE IF EXISTS fitzone_db;
CREATE DATABASE fitzone_db CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE fitzone_db;

-- 1. Entidad relacionada: Socio
CREATE TABLE socio (
                       id_socio INT AUTO_INCREMENT PRIMARY KEY,
                       rut VARCHAR(12) NOT NULL UNIQUE,
                       nombre VARCHAR(50) NOT NULL,
                       apellido VARCHAR(50) NOT NULL,
                       correo VARCHAR(100),
                       telefono VARCHAR(15)
);

-- 2. Catálogo normalizado: Tipos de Membresía
CREATE TABLE tipo_membresia (
                                id_tipo INT AUTO_INCREMENT PRIMARY KEY,
                                nombre_tipo VARCHAR(40) NOT NULL UNIQUE
);

INSERT INTO tipo_membresia (id_tipo, nombre_tipo) VALUES
                                                      (1, 'MUSCULACION'),
                                                      (2, 'GRUPAL'),
                                                      (3, 'PERSONALIZADA');

-- 3. Tabla padre: Membresía
CREATE TABLE membresia (
                           id_membresia INT AUTO_INCREMENT PRIMARY KEY,
                           id_socio INT NOT NULL,
                           id_tipo INT NOT NULL,
                           fecha_inicio DATE NOT NULL,
                           fecha_termino DATE NOT NULL,
                           estado VARCHAR(25) NOT NULL DEFAULT 'ACTIVA',
                           CONSTRAINT fk_membresia_socio FOREIGN KEY (id_socio) REFERENCES socio(id_socio),
                           CONSTRAINT fk_membresia_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_membresia(id_tipo)
);

-- 4. Subtipo 1: Detalle Musculación
CREATE TABLE detalle_musculacion (
                                     id_membresia INT PRIMARY KEY,
                                     acceso_maquinas BOOLEAN NOT NULL DEFAULT TRUE,
                                     evaluacion_fisica BOOLEAN NOT NULL DEFAULT FALSE,
                                     CONSTRAINT fk_det_musculacion FOREIGN KEY (id_membresia) REFERENCES membresia(id_membresia) ON DELETE CASCADE
);

-- 5. Subtipo 2: Detalle Clases Grupales
CREATE TABLE detalle_grupal (
                                id_membresia INT PRIMARY KEY,
                                disciplina VARCHAR(80) NOT NULL,
                                clases_semanales INT NOT NULL,
                                CONSTRAINT fk_det_grupal FOREIGN KEY (id_membresia) REFERENCES membresia(id_membresia) ON DELETE CASCADE
);

-- 6. Subtipo 3: Detalle Entrenamiento Personalizado
CREATE TABLE detalle_personalizada (
                                       id_membresia INT PRIMARY KEY,
                                       entrenador_asignado VARCHAR(100) NOT NULL,
                                       sesiones_mensuales INT NOT NULL,
                                       plan_nutricional BOOLEAN NOT NULL DEFAULT FALSE,
                                       CONSTRAINT fk_det_personalizada FOREIGN KEY (id_membresia) REFERENCES membresia(id_membresia) ON DELETE CASCADE
);

-- Datos iniciales de prueba
INSERT INTO socio (rut, nombre, apellido, correo, telefono) VALUES
                                                                ('19.456.789-2', 'Camila', 'Rojas Muñoz', 'camila.rojas@email.cl', '987654321'),
                                                                ('20.123.456-K', 'Matías', 'Soto Herrera', 'matias.soto@email.cl', '912345678');

INSERT INTO membresia (id_socio, id_tipo, fecha_inicio, fecha_termino, estado) VALUES
                                                                                   (1, 1, '2026-12-01', '2027-03-01', 'ACTIVA'),
                                                                                   (2, 2, '2026-12-05', '2027-01-05', 'ACTIVA');

INSERT INTO detalle_musculacion (id_membresia, acceso_maquinas, evaluacion_fisica) VALUES
    (1, TRUE, TRUE);

INSERT INTO detalle_grupal (id_membresia, disciplina, clases_semanales) VALUES
    (2, 'Spinning', 4);