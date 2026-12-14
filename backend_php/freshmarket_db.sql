-- =====================================================================
--  FreshMarket - Base de datos externa (MySQL / MariaDB en XAMPP)
--  Importar desde phpMyAdmin (pestaña "Importar") o desde consola:
--      mysql -u root < freshmarket_db.sql
-- =====================================================================

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
SET time_zone = "+01:00";
SET NAMES utf8mb4;

DROP DATABASE IF EXISTS freshmarket_db;
CREATE DATABASE freshmarket_db
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE freshmarket_db;

-- ---------------------------------------------------------------------
--  Tabla: productos  (catálogo maestro servido por productos.php)
-- ---------------------------------------------------------------------
CREATE TABLE productos (
    id           INT            NOT NULL AUTO_INCREMENT,
    nombre       VARCHAR(100)   NOT NULL,
    descripcion  TEXT,
    categoria    VARCHAR(50)    NOT NULL,
    precio       DECIMAL(10,2)  NOT NULL,
    stock        INT            NOT NULL DEFAULT 0,
    imagen_url   VARCHAR(255),
    PRIMARY KEY (id),
    KEY idx_productos_categoria (categoria),
    CONSTRAINT chk_productos_precio CHECK (precio >= 0),
    CONSTRAINT chk_productos_stock  CHECK (stock >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
--  Tabla: pedidos  (cabecera de los pedidos confirmados desde la app)
-- ---------------------------------------------------------------------
CREATE TABLE pedidos (
    id              INT            NOT NULL AUTO_INCREMENT,
    cliente_nombre  VARCHAR(100)   NOT NULL,
    direccion       VARCHAR(200)   NOT NULL,
    total           DECIMAL(10,2)  NOT NULL,
    fecha_pedido    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_pedidos_fecha (fecha_pedido)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
--  Tabla: lineas_pedido  (desglose de productos de cada pedido)
-- ---------------------------------------------------------------------
CREATE TABLE lineas_pedido (
    id               INT            NOT NULL AUTO_INCREMENT,
    pedido_id        INT            NOT NULL,
    producto_id      INT            NOT NULL,
    cantidad         INT            NOT NULL,
    precio_unitario  DECIMAL(10,2)  NOT NULL,
    PRIMARY KEY (id),
    KEY idx_lineas_pedido (pedido_id),
    KEY idx_lineas_producto (producto_id),
    CONSTRAINT fk_lineas_pedido
        FOREIGN KEY (pedido_id) REFERENCES pedidos (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_lineas_producto
        FOREIGN KEY (producto_id) REFERENCES productos (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_lineas_cantidad CHECK (cantidad > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
--  Datos de ejemplo: 15 productos
--  imagen_url admite una URL absoluta (https://...) o una ruta relativa a
--  la carpeta de la API (img/...). productos.php convierte las rutas
--  relativas en URL completas usando el host de la petición, así funcionan
--  igual desde el emulador (10.0.2.2) que desde un móvil (192.168.x.x).
--  Créditos de las imágenes: img/CREDITOS.md
-- ---------------------------------------------------------------------
INSERT INTO productos (id, nombre, descripcion, categoria, precio, stock, imagen_url) VALUES
(1,  'Leche Entera 1L',
     'Brick de leche entera UHT de origen nacional.',
     'Lácteos', 1.15, 42,
     'img/01_leche.jpg'),
(2,  'Yogur Natural (pack 4)',
     'Pack de cuatro yogures naturales sin azúcares añadidos.',
     'Lácteos', 1.49, 30,
     'img/02_yogur.jpg'),
(3,  'Queso Manchego Curado 250g',
     'Cuña de queso manchego D.O.P. curado, elaborado con leche de oveja.',
     'Lácteos', 4.95, 15,
     'img/03_queso_manchego.jpg'),
(4,  'Mantequilla 250g',
     'Mantequilla tradicional sin sal, ideal para repostería.',
     'Lácteos', 2.35, 20,
     'img/04_mantequilla.jpg'),
(5,  'Aguacate Hass (Malla 500g)',
     'Aguacate maduro listo para consumir.',
     'Frutería', 2.89, 18,
     'img/05_aguacate.jpg'),
(6,  'Plátano de Canarias 1kg',
     'Plátano de Canarias I.G.P., dulce y aromático.',
     'Frutería', 2.19, 35,
     'img/06_platano.jpg'),
(7,  'Manzana Golden 1kg',
     'Manzana Golden Delicious de cultivo nacional, crujiente y jugosa.',
     'Frutería', 1.99, 40,
     'img/07_manzana.jpg'),
(8,  'Tomate de Ensalada 1kg',
     'Tomate maduro de temporada, perfecto para ensaladas.',
     'Frutería', 2.29, 25,
     'img/08_tomate.jpg'),
(9,  'Barra de Pan',
     'Barra de pan del día horneada en nuestro obrador.',
     'Panadería', 0.65, 60,
     'img/09_barra_pan.jpg'),
(10, 'Croissants de Mantequilla (pack 4)',
     'Croissants hojaldrados elaborados con mantequilla.',
     'Panadería', 2.49, 22,
     'img/10_croissant.jpg'),
(11, 'Pan Integral 500g',
     'Pan de trigo integral con masa madre.',
     'Panadería', 1.79, 16,
     'img/11_pan_integral.jpg'),
(12, 'Agua Mineral 1,5L',
     'Agua mineral natural de mineralización débil.',
     'Bebidas', 0.45, 80,
     'img/12_agua.jpg'),
(13, 'Zumo de Naranja 1L',
     'Zumo 100% exprimido, sin azúcares añadidos.',
     'Bebidas', 2.15, 24,
     'img/13_zumo_naranja.jpg'),
(14, 'Aceite de Oliva Virgen Extra 1L',
     'Aceite de oliva virgen extra de primera presión en frío.',
     'Despensa', 8.95, 12,
     'img/14_aceite_oliva.png'),
(15, 'Huevos Camperos (docena)',
     'Docena de huevos camperos de gallinas criadas en libertad, talla L.',
     'Despensa', 3.19, 28,
     'img/15_huevos.jpg');

ALTER TABLE productos AUTO_INCREMENT = 16;
