-- =========================================================
-- CREACIÓN DE LA BASE DE DATOS Y USO
-- =========================================================

CREATE DATABASE restaurante_sabor_gourmet CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE restaurante_sabor_gourmet;

-- =========================================================
-- 1. TABLA ROLES
-- =========================================================
CREATE TABLE roles (
    id_rol INT AUTO_INCREMENT PRIMARY KEY,
    nombre_rol VARCHAR(50) NOT NULL UNIQUE
);

-- =========================================================
-- 2. TABLA USUARIOS
-- =========================================================
CREATE TABLE usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    usuario VARCHAR(50) NOT NULL UNIQUE,
    contraseña VARCHAR(255) NOT NULL,
    telefono VARCHAR(20),
    correo VARCHAR(100),
    estado ENUM('ACTIVO','INACTIVO') DEFAULT 'ACTIVO',
    id_rol INT,
    FOREIGN KEY (id_rol) REFERENCES roles(id_rol) ON UPDATE CASCADE ON DELETE RESTRICT
);

-- =========================================================
-- 3. TABLA CLIENTES
-- =========================================================
CREATE TABLE clientes (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100),
    dni VARCHAR(15) UNIQUE NOT NULL,
    telefono VARCHAR(20),
    correo VARCHAR(100),
    direccion VARCHAR(200),
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =========================================================
-- 4. TABLA MESAS
-- =========================================================
CREATE TABLE mesas (
    id_mesa INT AUTO_INCREMENT PRIMARY KEY,
    numero_mesa INT NOT NULL UNIQUE,
    capacity INT NOT NULL, -- Mapeado de 'capacidad'
    estado ENUM('DISPONIBLE','OCUPADA','RESERVADA') DEFAULT 'DISPONIBLE'
);

-- =========================================================
-- 5. TABLA CATEGORIAS
-- =========================================================
CREATE TABLE categorias (
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nombre_categoria VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(255)
);

-- =========================================================
-- 6. TABLA PRODUCTOS
-- =========================================================
CREATE TABLE productos (
    id_producto INT AUTO_INCREMENT PRIMARY KEY,
    nombre_producto VARCHAR(150) NOT NULL,
    descripcion TEXT,
    precio DECIMAL(10,2) NOT NULL,
    stock INT DEFAULT 0,
    stock_minimo INT DEFAULT 5,
    imagen VARCHAR(255),
    estado ENUM('DISPONIBLE','NO_DISPONIBLE') DEFAULT 'DISPONIBLE',
    id_categoria INT,
    FOREIGN KEY (id_categoria) REFERENCES categorias(id_categoria) ON UPDATE CASCADE ON DELETE RESTRICT
);

-- =========================================================
-- 7. TABLA INVENTARIO
-- =========================================================
CREATE TABLE inventario (
    id_inventario INT AUTO_INCREMENT PRIMARY KEY,
    id_producto INT,
    tipo_movimiento ENUM('ENTRADA','SALIDA') NOT NULL,
    cantidad INT NOT NULL,
    fecha_movimiento TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    observacion VARCHAR(255),
    FOREIGN KEY (id_producto) REFERENCES productos(id_producto) ON UPDATE CASCADE ON DELETE CASCADE
);

-- =========================================================
-- 8. TABLA RESERVAS
-- =========================================================
CREATE TABLE reservas (
    id_reserva INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT,
    id_mesa INT,
    fecha_reserva DATE NOT NULL,
    hora_reserva TIME NOT NULL,
    cantidad_personas INT NOT NULL,
    estado ENUM('RESERVADO','CONFIRMADO','CANCELADO') DEFAULT 'RESERVADO',
    observaciones VARCHAR(255),
    FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente) ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (id_mesa) REFERENCES mesas(id_mesa) ON UPDATE CASCADE ON DELETE CASCADE
);

-- =========================================================
-- 9. TABLA PEDIDOS
-- =========================================================
CREATE TABLE pedidos (
    id_pedido INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NULL,
    id_mesa INT NOT NULL,
    id_usuario INT NOT NULL,
    fecha_pedido TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    subtotal DECIMAL(10,2) DEFAULT 0.00,
    igv DECIMAL(10,2) DEFAULT 0.00,
    total DECIMAL(10,2) DEFAULT 0.00,
    estado ENUM('PENDIENTE','PREPARACION','ENTREGADO','PAGADO') DEFAULT 'PENDIENTE',
    FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente) ON UPDATE CASCADE ON DELETE SET NULL,
    FOREIGN KEY (id_mesa) REFERENCES mesas(id_mesa) ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON UPDATE CASCADE ON DELETE RESTRICT
);

-- =========================================================
-- 10. TABLA DETALLE PEDIDOS
-- =========================================================
CREATE TABLE detalle_pedidos (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (id_pedido) REFERENCES pedidos(id_pedido) ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (id_producto) REFERENCES productos(id_producto) ON UPDATE CASCADE ON DELETE RESTRICT
);

-- =========================================================
-- 11. TABLA PAGOS
-- =========================================================
CREATE TABLE pagos (
    id_pago INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido INT NOT NULL,
    metodo_pago ENUM('EFECTIVO','TARJETA','YAPE','PLIN') NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    fecha_pago TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_pedido) REFERENCES pedidos(id_pedido) ON UPDATE CASCADE ON DELETE RESTRICT
);

-- =========================================================
-- 12. TABLA COMPROBANTES
-- =========================================================
CREATE TABLE comprobantes (
    id_comprobante INT AUTO_INCREMENT PRIMARY KEY,
    id_pago INT NOT NULL,
    tipo_comprobante ENUM('BOLETA','FACTURA') NOT NULL,
    numero_comprobante VARCHAR(50) UNIQUE NOT NULL,
    fecha_emision TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_pago) REFERENCES pagos(id_pago) ON UPDATE CASCADE ON DELETE CASCADE
);

-- =========================================================
-- INSERCIÓN DE DATOS DE PRUEBA
-- =========================================================

-- A. ROLES
INSERT INTO roles (id_rol, nombre_rol) VALUES
(1, 'Administrador'),
(2, 'CAJERO'),
(3, 'MOZO'),
(4, 'COCINA');

-- B. USUARIOS DE PRUEBA
-- Nota: Se agregó el rol 2 (CAJERO) a Anita Pérez para que sea consistente con la FK
INSERT INTO usuarios (nombre, apellido, usuario, contraseña, telefono, correo, estado, id_rol) VALUES
('Sergio', 'Soto', 'admin', 'admin123', '999999999', 'admin@saborgourmet.com', 'ACTIVO', 1),
('Carlos', 'Mozo', 'mozo', 'mozo123', '987654321', 'carlos.mozo@saborgourmet.com', 'ACTIVO', 3),
('Julio', 'Cocina', 'cocina', 'cocina123', '987654322', 'julio.cocina@saborgourmet.com', 'ACTIVO', 4),
('Anita', 'Perez', 'cajera', 'cajera123', '987654369', 'anita.cajera@saborgourmet.com', 'ACTIVO', 2);

-- C. MESAS (8 MESAS)
INSERT INTO mesas (numero_mesa, capacity, estado) VALUES
(1, 4, 'DISPONIBLE'),
(2, 4, 'DISPONIBLE'),
(3, 2, 'DISPONIBLE'),
(4, 6, 'DISPONIBLE'),
(5, 8, 'DISPONIBLE'),
(6, 4, 'DISPONIBLE'),
(7, 2, 'DISPONIBLE'),
(8, 6, 'DISPONIBLE');

-- D. CATEGORÍAS (Tus 4 categorías en orden)
INSERT INTO categorias (id_categoria, nombre_categoria, descripcion) VALUES
(1, 'Entradas', 'Platos fríos y calientes para iniciar'),
(2, 'Segundos', 'Platos fuertes y especialidades culinarias principales'),
(3, 'Postres', 'Postres típicos tradicionales y dulces'),
(4, 'Bebidas', 'Bebidas tradicionales, refrescos, infusiones y cocteles');

-- E. PRODUCTOS (6 entradas, 15 segundos, 7 postres, 6 bebidas con stock inicial)
INSERT INTO productos (nombre_producto, descripcion, precio, stock, stock_minimo, imagen, estado, id_categoria) VALUES
-- 1. ENTRADAS (6)
('Ceviche Clásico', 'Pescado fresco marinado en jugo de limón, acompañado de camote y choclo', 35.00, 50, 10, '', 'DISPONIBLE', 1),
('Causa Rellena de Pollo', 'Masa de papa amarilla sazonada con ají amarillo, rellena de pollo y palta', 18.00, 40, 10, '', 'DISPONIBLE', 1),
('Papa a la Huancaina', 'Rodajas de papa sancochada bañadas en salsa de ají amarillo y queso', 15.00, 60, 10, '', 'DISPONIBLE', 1),
('Anticuchos de Corazón', 'Dos brochetas de corazón de res marinado en ají panca, con papa y choclo', 22.00, 35, 8, '', 'DISPONIBLE', 1),
('Choclo con Queso', 'Choclo tierno desgranado servido con tajadas de queso fresco andino', 12.00, 30, 5, '', 'DISPONIBLE', 1),
('Tamal Criollo', 'Masa de maíz suave rellena de pollo o cerdo, envuelta en hoja de plátano', 10.00, 25, 5, '', 'DISPONIBLE', 1),

-- 2. SEGUNDOS (15)
('Lomo Saltado', 'Trozos de res salteados al wok con cebolla, tomate, papas fritas y arroz', 38.00, 45, 10, '', 'DISPONIBLE', 2),
('Ají de Gallina', 'Pechuga deshilachada en crema de ají amarillo, leche, pecanas, arroz y papa', 28.00, 40, 10, '', 'DISPONIBLE', 2),
('Arroz con Pato', 'Arroz norteño sazonado con cilantro y cerveza, con pierna de pato tierna', 42.00, 20, 5, '', 'DISPONIBLE', 2),
('Seco de Cabrito', 'Guiso de cabrito macerado en chicha de jora, servido con frijoles y arroz', 40.00, 25, 5, '', 'DISPONIBLE', 2),
('Carapulcra con Sopa Seca', 'Combinado chinchano de papa seca guisada y tallarines sazonados', 32.00, 30, 5, '', 'DISPONIBLE', 2),
('Arroz con Pollo', 'Clásico arroz verde con cilantro, verduras y una pieza de pollo dorada', 26.00, 40, 10, '', 'DISPONIBLE', 2),
('Tallarines Saltados de Res', 'Fideos gruesos salteados al wok con carne, cebolla, tomate y cebollita china', 34.00, 35, 8, '', 'DISPONIBLE', 2),
('Pollo a la Brasa (1/4)', 'Cuarto de pollo marinado al horno de brasas, con papas fritas y ensalada', 24.00, 50, 15, '', 'DISPONIBLE', 2),
('Chicharrón de Pescado', 'Trozos de pescado fritos al revoco, acompañados de yuca frita y salsa criolla', 30.00, 30, 8, '', 'DISPONIBLE', 2),
('Arroz Chaufa de Pollo', 'Arroz frito al estilo oriental con trozos de pollo, huevo y cebollita china', 22.00, 60, 15, '', 'DISPONIBLE', 2),
('Tacu Tacu con Sábana de Res', 'Mezcla frita de arroz y frijoles, coronada con un filete de res delgado', 35.00, 20, 5, '', 'DISPONIBLE', 2),
('Pachamanca a la Olla', 'Carnes de pollo y cerdo sazonadas con chincho y huacatay, papas, habas y camote', 38.00, 25, 5, '', 'DISPONIBLE', 2),
('Chupe de Camarones', 'Sopa concentrada de camarones con leche, queso, huevo, arroz y huacatay', 45.00, 15, 4, '', 'DISPONIBLE', 2),
('Rocoto Relleno', 'Rocoto horneado relleno de carne picada picante y pasas, con queso fundido', 28.00, 25, 5, '', 'DISPONIBLE', 2),
('Escabeche de Pollo', 'Presa de pollo dorada cubierta con un escabeche jugoso de cebollas y ají', 26.00, 30, 5, '', 'DISPONIBLE', 2),

-- 3. POSTRES (7)
('Suspiro a la Limeña', 'Dulce tradicional a base de manjarblanco y yemas, con merengue al oporto', 12.00, 30, 5, '', 'DISPONIBLE', 3),
('Mazamorra Morada', 'Postre limeño de maíz morado, frutas secas y harina de camote', 8.00, 50, 10, '', 'DISPONIBLE', 3),
('Arroz con Leche', 'Arroz cocido con leche condensada, evaporada, canela y pasas', 8.00, 50, 10, '', 'DISPONIBLE', 3),
('Picarones', 'Cuatro aros fritos de masa de camote y zapallo, bañados en miel de chancaca', 10.00, 45, 10, '', 'DISPONIBLE', 3),
('Crema Volteada', 'Flan casero horneado a baño María con un baño suave de caramelo', 10.00, 25, 5, '', 'DISPONIBLE', 3),
('Leche Asada', 'Postre horneado a base de leche, huevos y vainilla con capa dorada', 7.00, 30, 5, '', 'DISPONIBLE', 3),
('Alfajores de Harina', 'Porción de tres alfajores suaves rellenos de abundante manjarblanco', 6.00, 40, 8, '', 'DISPONIBLE', 3),

-- 4. BEBIDAS (6)
('Chicha Morada (Jarra 1L)', 'Refresco natural de maíz morado, piña, manzana, limón y canela', 15.00, 80, 15, '', 'DISPONIBLE', 4),
('Inca Kola Personal', 'Bebida gaseosa de sabor nacional de 500ml', 6.00, 120, 24, '', 'DISPONIBLE', 4),
('Pisco Sour Clásico', 'Cóctel bandera con pisco, limón, jarabe de goma y clara de huevo', 20.00, 50, 10, '', 'DISPONIBLE', 4),
('Maracuyá Natural (Jarra 1L)', 'Jarra de refresco natural de pura pulpa de maracuyá', 14.00, 60, 15, '', 'DISPONIBLE', 4),
('Chicha de Jora', 'Bebida ancestral de maíz fermentado, tradicional del norte peruano', 10.00, 30, 5, '', 'DISPONIBLE', 4),
('Emoliente Especial', 'Bebida caliente de cebada, linaza, alfalfa, limón y hierbas', 7.00, 40, 10, '', 'DISPONIBLE', 4);
