DROP DATABASE IF EXISTS fitzone_db;
CREATE DATABASE fitzone_db CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE fitzone_db;

CREATE TABLE socio (
                       id_socio INT AUTO_INCREMENT PRIMARY KEY,
                       rut VARCHAR(15) NOT NULL UNIQUE,
                       nombre VARCHAR(50) NOT NULL,
                       apellido VARCHAR(50) NOT NULL,
                       telefono VARCHAR(20)
);

CREATE TABLE membresia (
                           id_membresia INT AUTO_INCREMENT PRIMARY KEY,
                           codigo VARCHAR(20) NOT NULL UNIQUE,
                           id_socio INT NOT NULL,
                           tipo VARCHAR(20) NOT NULL,
                           estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
                           meses INT NOT NULL,
                           precio_base DOUBLE NOT NULL,
                           CONSTRAINT fk_membresia_socio FOREIGN KEY (id_socio) REFERENCES socio(id_socio)
);

CREATE TABLE detalle_musculacion (
                                     id_membresia INT PRIMARY KEY,
                                     acceso_24_7 BOOLEAN NOT NULL DEFAULT FALSE,
                                     evaluacion_fisica BOOLEAN NOT NULL DEFAULT FALSE,
                                     CONSTRAINT fk_det_musculacion FOREIGN KEY (id_membresia) REFERENCES membresia(id_membresia) ON DELETE CASCADE
);

CREATE TABLE detalle_grupal (
                                id_membresia INT PRIMARY KEY,
                                disciplina VARCHAR(60) NOT NULL,
                                clases_semanales INT NOT NULL,
                                CONSTRAINT fk_det_grupal FOREIGN KEY (id_membresia) REFERENCES membresia(id_membresia) ON DELETE CASCADE
);

INSERT INTO socio (rut, nombre, apellido, telefono) VALUES
                                                        ('19.456.789-2', 'Camila', 'Rojas', '987654321'),
                                                        ('20.123.456-8', 'Matías', 'Soto', '912345678');

INSERT INTO membresia (codigo, id_socio, tipo, estado, meses, precio_base) VALUES
                                                                               ('FZ-001', 1, 'MUSCULACION', 'ACTIVA', 3, 25000),
                                                                               ('FZ-002', 2, 'GRUPAL', 'PENDIENTE', 1, 30000);

INSERT INTO detalle_musculacion (id_membresia, acceso_24_7, evaluacion_fisica) VALUES (1, TRUE, TRUE);
INSERT INTO detalle_grupal (id_membresia, disciplina, clases_semanales) VALUES (2, 'Spinning', 4);