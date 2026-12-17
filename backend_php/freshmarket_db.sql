-- ============================================================
--  FreshMarket - Base de datos MySQL (XAMPP / phpMyAdmin)
--  Importar en phpMyAdmin: pestaña "Importar" o pegar en "SQL"
-- ============================================================

DROP DATABASE IF EXISTS freshmarket_db;
CREATE DATABASE freshmarket_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE freshmarket_db;

-- ------------------------------------------------------------
-- Catálogo de productos (precios SIN IVA)
-- ------------------------------------------------------------
CREATE TABLE productos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  descripcion TEXT,
  categoria VARCHAR(50) NOT NULL,
  precio DECIMAL(10,2) NOT NULL,
  stock INT NOT NULL DEFAULT 0,
  imagen_url VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- Cabecera de los pedidos
-- ------------------------------------------------------------
CREATE TABLE pedidos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  cliente_nombre VARCHAR(100) NOT NULL,
  direccion VARCHAR(200),
  total DECIMAL(10,2) NOT NULL,
  fecha_pedido DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- Líneas (productos) de cada pedido
-- ------------------------------------------------------------
CREATE TABLE lineas_pedido (
  id INT AUTO_INCREMENT PRIMARY KEY,
  pedido_id INT NOT NULL,
  producto_id INT NOT NULL,
  cantidad INT NOT NULL,
  precio_unitario DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (pedido_id) REFERENCES pedidos(id) ON DELETE CASCADE,
  FOREIGN KEY (producto_id) REFERENCES productos(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------
-- Datos de ejemplo: 17 productos con stock en 5 categorías
-- Categorías (siempre escritas igual): Frutería, Verdura, Lácteos, Panadería, Bebidas
-- El último (stock 0) sirve para comprobar que productos.php no devuelve los agotados
-- ------------------------------------------------------------
INSERT INTO productos (nombre, descripcion, categoria, precio, stock, imagen_url) VALUES
('Manzana Roja (1 kg)', 'Manzanas rojas dulces y crujientes.', 'Frutería', 2.45, 30, 'https://upload.wikimedia.org/wikipedia/commons/thumb/1/15/Red_Apple.jpg/330px-Red_Apple.jpg'),
('Plátano de Canarias (1 kg)', 'Plátano de Canarias IGP.', 'Frutería', 2.10, 25, 'https://upload.wikimedia.org/wikipedia/commons/thumb/4/4c/Bananas.jpg/330px-Bananas.jpg'),
('Naranja de Valencia (2 kg)', 'Naranjas de zumo de temporada.', 'Frutería', 3.20, 20, 'https://upload.wikimedia.org/wikipedia/commons/thumb/e/e3/Oranges_-_whole-halved-segment.jpg/330px-Oranges_-_whole-halved-segment.jpg'),
('Fresas (500 g)', 'Fresas de Huelva en tarrina.', 'Frutería', 2.95, 15, 'https://upload.wikimedia.org/wikipedia/commons/thumb/e/e1/Strawberries.jpg/330px-Strawberries.jpg'),
('Aguacate Hass (Malla 500 g)', 'Aguacate maduro listo para consumir.', 'Frutería', 2.89, 18, 'https://upload.wikimedia.org/wikipedia/commons/thumb/c/c9/Avocado_Hass_-_single_and_halved.jpg/330px-Avocado_Hass_-_single_and_halved.jpg'),
('Tomate (1 kg)', 'Tomate maduro para ensalada.', 'Verdura', 1.85, 22, 'https://upload.wikimedia.org/wikipedia/commons/thumb/8/89/Tomato_je.jpg/330px-Tomato_je.jpg'),
('Lechuga Iceberg', 'Una unidad de lechuga iceberg.', 'Verdura', 0.95, 15, 'https://upload.wikimedia.org/wikipedia/commons/thumb/d/da/Iceberg_lettuce_in_SB.jpg/330px-Iceberg_lettuce_in_SB.jpg'),
('Zanahorias (1 kg)', 'Bolsa de zanahorias frescas.', 'Verdura', 0.99, 28, 'https://upload.wikimedia.org/wikipedia/commons/thumb/e/e6/Carrots.JPG/330px-Carrots.JPG'),
('Patatas (3 kg)', 'Saco de patatas para freír y guisar.', 'Verdura', 3.49, 12, 'https://upload.wikimedia.org/wikipedia/commons/thumb/f/f3/Potatoes.jpg/330px-Potatoes.jpg'),
('Leche Entera (1 L)', 'Brick de leche entera UHT de origen nacional.', 'Lácteos', 1.15, 42, 'https://upload.wikimedia.org/wikipedia/commons/thumb/0/0e/Milk_glass.jpg/330px-Milk_glass.jpg'),
('Yogur Natural (pack 4)', 'Yogur natural sin azúcar añadido.', 'Lácteos', 1.30, 18, 'https://upload.wikimedia.org/wikipedia/commons/thumb/0/05/Yogurt.jpg/330px-Yogurt.jpg'),
('Queso Brie (200 g)', 'Queso brie cremoso de pasta blanda.', 'Lácteos', 3.75, 10, 'https://upload.wikimedia.org/wikipedia/commons/thumb/8/88/Brie_01.jpg/330px-Brie_01.jpg'),
('Huevos Camperos (docena)', 'Huevos de gallinas camperas, talla L.', 'Lácteos', 2.60, 24, 'https://upload.wikimedia.org/wikipedia/commons/thumb/6/6a/Eggs_in_carton.jpg/330px-Eggs_in_carton.jpg'),
('Barra de Pan (250 g)', 'Barra de pan horneada cada mañana.', 'Panadería', 0.80, 35, 'https://upload.wikimedia.org/wikipedia/commons/thumb/f/f5/Baguettes_-_stonesoup.jpg/330px-Baguettes_-_stonesoup.jpg'),
('Croissant de Mantequilla', 'Croissant artesano de mantequilla.', 'Panadería', 0.95, 20, 'https://upload.wikimedia.org/wikipedia/commons/thumb/3/3b/Croissant%2C_whole.jpg/330px-Croissant%2C_whole.jpg'),
('Zumo de Naranja (1 L)', 'Zumo de naranja exprimido refrigerado.', 'Bebidas', 2.25, 16, 'https://upload.wikimedia.org/wikipedia/commons/thumb/f/fd/Orange_juice_1.jpg/330px-Orange_juice_1.jpg'),
('Agua Mineral (1,5 L)', 'Botella de agua mineral natural.', 'Bebidas', 0.45, 60, 'https://upload.wikimedia.org/wikipedia/commons/7/71/Water_bottle.jpg'),
('Aceite de Oliva Virgen Extra (1 L)', 'Producto agotado: no debe salir en el catálogo (stock 0).', 'Despensa', 8.50, 0, NULL);
