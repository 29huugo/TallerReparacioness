-- Esquema para el proyecto TallerReparaciones
-- Base de datos esperada por src/main/resources/conexion.properties: taller

DROP DATABASE IF EXISTS taller;
CREATE DATABASE taller CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE taller;

CREATE TABLE usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    dni VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    password CHAR(64) NOT NULL,
    rol ENUM('mecanico', 'administrador') NOT NULL
);

CREATE TABLE cliente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    email VARCHAR(150),
    dni VARCHAR(20) NOT NULL UNIQUE,
    telefono VARCHAR(30)
);

CREATE TABLE vehiculo (
    id INT AUTO_INCREMENT PRIMARY KEY,
    matricula VARCHAR(20) NOT NULL UNIQUE,
    marca VARCHAR(80) NOT NULL,
    modelo VARCHAR(80) NOT NULL,
    cliente_id INT NOT NULL,
    CONSTRAINT fk_vehiculo_cliente
        FOREIGN KEY (cliente_id) REFERENCES cliente(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

CREATE TABLE reparacion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    descripcion VARCHAR(255) NOT NULL,
    fecha_entrada INT NOT NULL,
    coste DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    vehiculo_id INT NOT NULL,
    usuario_id INT NOT NULL,
    CONSTRAINT fk_reparacion_vehiculo
        FOREIGN KEY (vehiculo_id) REFERENCES vehiculo(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_reparacion_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuario(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- Usuarios semilla:
-- admin / admin123
-- juan / mecanico123
INSERT INTO usuario (dni, nombre, password, rol) VALUES
('11111111A', 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'administrador'),
('22222222B', 'juan',  '395ea8acc1002d20a3df1a4cae10c8947e177b36dc7696d8073bc8064c01ba70', 'mecanico');

INSERT INTO cliente (nombre, email, dni, telefono) VALUES
('Carlos Perez', 'carlos@example.com', '33333333C', '600111222'),
('Laura Gomez', 'laura@example.com', '44444444D', '600333444');

INSERT INTO vehiculo (matricula, marca, modelo, cliente_id) VALUES
('1234ABC', 'SEAT', 'Leon', 1),
('5678DEF', 'Renault', 'Clio', 2);

-- fecha_entrada es epochDay (int) segun el codigo Java
INSERT INTO reparacion (descripcion, fecha_entrada, coste, vehiculo_id, usuario_id) VALUES
('Cambio de aceite y filtros', 20000, 89.90, 1, 2),
('Sustitucion de pastillas de freno', 20001, 140.00, 2, 1),
('Diagnostico electrico', 20002, 0.00, 1, 2);
