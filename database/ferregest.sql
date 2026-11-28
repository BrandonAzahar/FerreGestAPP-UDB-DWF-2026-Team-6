SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS ferregest CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ferregest;

-- ========================================================
-- TABLA: categorias
-- ========================================================
CREATE TABLE IF NOT EXISTS categorias (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT
);

-- ========================================================
-- TABLA: productos
-- ========================================================
CREATE TABLE IF NOT EXISTS productos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    precio DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    categoria_id INT,
    FOREIGN KEY (categoria_id) REFERENCES categorias(id) ON DELETE SET NULL
);

-- ========================================================
-- TABLA: roles (Fase 4 - Seguridad y Control de Acceso)
-- ========================================================
CREATE TABLE IF NOT EXISTS roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    descripcion VARCHAR(255)
);

-- ========================================================
-- TABLA: usuarios (Fase 4 - Usuarios y Cifrado BCrypt)
-- ========================================================
CREATE TABLE IF NOT EXISTS usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nombre_completo VARCHAR(150) NOT NULL,
    rol_id INT NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (rol_id) REFERENCES roles(id) ON DELETE RESTRICT
);

-- ========================================================
-- DATOS SEMILLA: Categorías
-- ========================================================
INSERT INTO categorias (id, nombre, descripcion) VALUES 
(1, 'Herramientas Manuales', 'Martillos, destornilladores, llaves, pinzas y similares'),
(2, 'Materiales de Construcción', 'Cemento, arena, grava, varillas de acero, etc.'),
(3, 'Electricidad', 'Cables, enchufes, interruptores, focos'),
(4, 'Plomería', 'Tubos, llaves, pegamentos, válvulas'),
(5, 'Pinturas', 'Pinturas de agua, aceite, brochas, rodillos')
ON DUPLICATE KEY UPDATE nombre=VALUES(nombre), descripcion=VALUES(descripcion);

-- ========================================================
-- DATOS SEMILLA: Productos
-- ========================================================
INSERT INTO productos (id, nombre, descripcion, precio, stock, categoria_id) VALUES 
(1, 'Martillo de Carpintero 16oz', 'Martillo con mango de madera resistente', 15.50, 50, 1),
(2, 'Destornillador Phillips', 'Destornillador cruz de acero inoxidable, punta magnética', 5.20, 100, 1),
(3, 'Saco de Cemento 50kg', 'Cemento Portland gris para construcción general', 8.50, 200, 2),
(4, 'Cable Calibre 12 THW', 'Cable eléctrico rojo de 100 metros', 45.00, 30, 3),
(5, 'Tubo PVC 1/2 pulgada', 'Tubo PVC para agua potable', 3.20, 150, 4)
ON DUPLICATE KEY UPDATE nombre=VALUES(nombre), descripcion=VALUES(descripcion), precio=VALUES(precio), stock=VALUES(stock), categoria_id=VALUES(categoria_id);

-- ========================================================
-- DATOS SEMILLA: Roles
-- ========================================================
INSERT INTO roles (id, nombre, descripcion) VALUES 
(1, 'ROLE_ADMIN', 'Administrador con acceso total al sistema y funciones de gestión'),
(2, 'ROLE_VENDEDOR', 'Vendedor con acceso operativo al inventario y consultas')
ON DUPLICATE KEY UPDATE nombre=VALUES(nombre), descripcion=VALUES(descripcion);

-- ========================================================
-- DATOS SEMILLA: Usuarios con contraseña cifrada BCrypt ($2a$10$...)
-- Contraseñas en texto plano:
-- admin -> admin123
-- vendedor -> vendedor123
-- ========================================================
INSERT INTO usuarios (id, username, password, nombre_completo, rol_id, activo) VALUES
(1, 'admin', '$2a$10$XXhhHIJeWVIgmIwH/ihDQeasBp06Adh0zoplAP0de.39e2JqAjRui', 'Administrador General', 1, TRUE),
(2, 'vendedor', '$2a$10$RkUZou0mz25bJMWrUFnQR.OiO0nYJ2pEDzPfNgK0v0dBuHihbPzyi', 'Vendedor Mostrador', 2, TRUE)
ON DUPLICATE KEY UPDATE password=VALUES(password), nombre_completo=VALUES(nombre_completo), rol_id=VALUES(rol_id), activo=VALUES(activo);
