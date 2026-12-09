-- Fidness - Proyecto academico
-- Ejecutar con una cuenta administradora de MySQL.
-- No elimina bases de datos ni rutinas existentes.
CREATE DATABASE IF NOT EXISTS fidness CHARACTER SET utf8mb4;
USE fidness;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS usuarios (
 id_usuario INT AUTO_INCREMENT PRIMARY KEY,
 nombre VARCHAR(100) NOT NULL,
 usuario VARCHAR(50) NOT NULL UNIQUE,
 contrasena_hash VARCHAR(255) NOT NULL
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS ejercicios (
 id_ejercicio INT AUTO_INCREMENT PRIMARY KEY,
 nombre VARCHAR(100) NOT NULL,
 tipo VARCHAR(50) NOT NULL,
 descripcion TEXT NOT NULL,
 instrucciones TEXT NOT NULL
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS rutinas (
 id_rutina INT AUTO_INCREMENT PRIMARY KEY,
 id_usuario INT NOT NULL,
 nombre VARCHAR(100) NOT NULL,
 FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS rutina_ejercicios (
 id_detalle INT AUTO_INCREMENT PRIMARY KEY,
 id_rutina INT NOT NULL,
 id_ejercicio INT NOT NULL,
 FOREIGN KEY (id_rutina) REFERENCES rutinas(id_rutina),
 FOREIGN KEY (id_ejercicio) REFERENCES ejercicios(id_ejercicio)
) ENGINE=InnoDB;

-- Usuario de demostracion local. No usar estas credenciales en produccion.
INSERT INTO usuarios (nombre, usuario, contrasena_hash)
SELECT 'Usuario Fidness', 'admin', SHA2('1234',256)
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE usuario='admin');

-- Catalogo inicial. Evita repetir nombres existentes al ejecutar otra vez.
INSERT INTO ejercicios (nombre, tipo, descripcion, instrucciones)
SELECT 'Sentadillas', 'Pierna', 'Ejercicio para fortalecer las piernas.', 'Bajar lentamente flexionando las rodillas y volver a subir.'
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Sentadillas');

INSERT INTO ejercicios (nombre, tipo, descripcion, instrucciones)
SELECT 'Zancadas', 'Pierna', 'Ejercicio para trabajar las piernas.', 'Dar un paso hacia adelante, bajar el cuerpo y volver a la posición inicial.'
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Zancadas');

INSERT INTO ejercicios (nombre, tipo, descripcion, instrucciones)
SELECT 'Curl de bíceps', 'Brazo', 'Ejercicio para fortalecer los brazos.', 'Levantar el peso flexionando los codos y bajar lentamente.'
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Curl de bíceps');

INSERT INTO ejercicios (nombre, tipo, descripcion, instrucciones)
SELECT 'Extensión de tríceps', 'Brazo', 'Ejercicio para trabajar la parte posterior del brazo.', 'Extender los brazos de forma controlada y volver a la posición inicial.'
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Extensión de tríceps');

INSERT INTO ejercicios (nombre, tipo, descripcion, instrucciones)
SELECT 'Remo', 'Espalda', 'Ejercicio para fortalecer la espalda.', 'Llevar los brazos hacia atrás manteniendo la espalda recta.'
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Remo');

INSERT INTO ejercicios (nombre, tipo, descripcion, instrucciones)
SELECT 'Jalón al pecho', 'Espalda', 'Ejercicio para trabajar la espalda.', 'Jalar la barra hacia el pecho y regresar lentamente.'
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Jalón al pecho');

INSERT INTO ejercicios (nombre, tipo, descripcion, instrucciones)
SELECT 'Elevación de talones', 'Pierna', 'Ejercicio para fortalecer las piernas.', 'Subir lentamente sobre las puntas de los pies y volver a bajar.'
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Elevación de talones');

-- CONFIGURACION DEL USUARIO MYSQL (ejecutar por separado).
-- Sustituir la contrasena de ejemplo antes de ejecutar estas instrucciones.
-- CREATE USER 'fidness_app'@'localhost' IDENTIFIED BY 'REEMPLAZAR_CON_CONTRASENA_SEGURA';
-- GRANT SELECT, INSERT ON fidness.* TO 'fidness_app'@'localhost';
-- Configurar FIDNESS_DB_PASSWORD en Windows con esa contrasena.

SHOW TABLES;
SELECT id_ejercicio, nombre, tipo FROM ejercicios ORDER BY id_ejercicio;
