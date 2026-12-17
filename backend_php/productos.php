<?php
// GET productos.php            -> todos los productos con stock
// GET productos.php?categoria=Lácteos
// GET productos.php?q=leche
require 'conexion.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    responder(405, ['estado' => 'error', 'mensaje' => 'Método no permitido']);
}

try {
    $sql = 'SELECT id, nombre, descripcion, categoria, precio, stock, imagen_url
            FROM productos WHERE stock > 0';
    $params = [];

    // Filtros opcionales, siempre con parámetros (nunca concatenando el valor en el SQL)
    if (!empty($_GET['categoria'])) {
        $sql .= ' AND categoria = ?';
        $params[] = $_GET['categoria'];
    }
    if (!empty($_GET['q'])) {
        $sql .= ' AND nombre LIKE ?';
        $params[] = '%' . $_GET['q'] . '%';
    }
    $sql .= ' ORDER BY categoria, nombre';

    $stmt = $pdo->prepare($sql);
    $stmt->execute($params);
    $productos = $stmt->fetchAll();

    // MySQL devuelve los números como texto: los pasamos a número para el JSON
    foreach ($productos as &$p) {
        $p['id'] = (int)$p['id'];
        $p['precio'] = (float)$p['precio'];
        $p['stock'] = (int)$p['stock'];
    }
    unset($p);

    responder(200, ['estado' => 'ok', 'productos' => $productos]);
} catch (PDOException $e) {
    responder(500, ['estado' => 'error', 'mensaje' => 'Error al consultar los productos']);
}
