DROP DATABASE IF EXISTS fitzone_db;
CREATE DATABASE fitzone_db CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE fitzone_db;

-- 1. Entidad relacionada: Socio
CREATE TABLE socio (
                       rut VARCHAR(12) PRIMARY KEY,
                       nombre_completo VARCHAR(100) NOT NULL,
                       telefono CHAR(9) NOT NULL,
                       edad INT NOT NULL
);

-- 2. Catálogo normalizado: Tipos de Membresía
CREATE TABLE tipo_membresia (
                                id_tipo INT AUTO_INCREMENT PRIMARY KEY,
                                nombre_tipo VARCHAR(40) NOT NULL UNIQUE
);

INSERT INTO tipo_membresia (id_tipo, nombre_tipo) VALUES
                                                      (1, 'Musculación'),
                                                      (2, 'Clases Grupales'),
                                                      (3, 'Entrenamiento Personalizado');

-- 3. Elemento principal: Membresía
CREATE TABLE membresia (
                           codigo VARCHAR(15) PRIMARY KEY,
                           rut_socio VARCHAR(12) NOT NULL,
                           id_tipo INT NOT NULL,
                           fecha_inicio DATE NOT NULL,
                           duracion_meses INT NOT NULL,
                           estado ENUM('Pendiente de pago', 'Activa', 'Suspendida', 'Finalizada') NOT NULL DEFAULT 'Pendiente de pago',

    -- Subtipo 1: Musculación
                           acceso_pesas VARCHAR(20) NULL,
                           evaluacion_inicial BOOLEAN NULL,

    -- Subtipo 2: Clases Grupales
                           disciplina VARCHAR(30) NULL,
                           cupos_semanales INT NULL,

    -- Subtipo 3: Entrenamiento Personalizado
                           sesiones_semana INT NULL,
                           objetivo VARCHAR(40) NULL,

                           CONSTRAINT fk_membresia_socio FOREIGN KEY (rut_socio) REFERENCES socio(rut),
                           CONSTRAINT fk_membresia_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_membresia(id_tipo)
);

-- Datos iniciales de prueba
INSERT INTO socio (rut, nombre_completo, telefono, edad) VALUES
                                                             ('19.456.789-2', 'Camila Rojas Muñoz', '987654321', 26),
                                                             ('20.123.456-K', 'Matías Soto Herrera', '912345678', 31);

INSERT INTO membresia (codigo, rut_socio, id_tipo, fecha_inicio, duracion_meses, estado, acceso_pesas, evaluacion_inicial) VALUES
    ('MEM-2026-001', '19.456.789-2', 1, '2026-12-01', 3, 'Activa', 'Libre', TRUE);

INSERT INTO membresia (codigo, rut_socio, id_tipo, fecha_inicio, duracion_meses, estado, disciplina, cupos_semanales) VALUES
    ('MEM-2026-002', '20.123.456-K', 2, '2026-12-05', 1, 'Pendiente de pago', 'Spinning', 4);