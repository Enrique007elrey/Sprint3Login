<?php
// GET historial_pedidos.php              -> todos los pedidos (más recientes primero)
// GET historial_pedidos.php?cliente=Laura -> solo los de ese cliente
require 'conexion.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    responder(405, ['estado' => 'error', 'mensaje' => 'Método no permitido']);
}

try {
    // 1. Cabeceras de los pedidos
    $sql = 'SELECT id, cliente_nombre, direccion, total, fecha_pedido FROM pedidos';
    $params = [];
    if (!empty($_GET['cliente'])) {
        $sql .= ' WHERE cliente_nombre LIKE ?';
        $params[] = '%' . $_GET['cliente'] . '%';
    }
    $sql .= ' ORDER BY fecha_pedido DESC, id DESC';

    $stmt = $pdo->prepare($sql);
    $stmt->execute($params);
    $pedidos = $stmt->fetchAll();

    // 2. Líneas de cada pedido, con el nombre del producto (JOIN)
    $stmtLineas = $pdo->prepare(
        'SELECT l.producto_id, p.nombre, l.cantidad, l.precio_unitario
         FROM lineas_pedido l
         JOIN productos p ON p.id = l.producto_id
         WHERE l.pedido_id = ?
         ORDER BY l.id'
    );

    foreach ($pedidos as &$pedido) {
        $pedido['id'] = (int)$pedido['id'];
        $pedido['total'] = (float)$pedido['total'];

        $stmtLineas->execute([$pedido['id']]);
        $lineas = $stmtLineas->fetchAll();
        foreach ($lineas as &$l) {
            $l['producto_id'] = (int)$l['producto_id'];
            $l['cantidad'] = (int)$l['cantidad'];
            $l['precio_unitario'] = (float)$l['precio_unitario'];
        }
        unset($l);
        $pedido['lineas'] = $lineas;
    }
    unset($pedido);

    responder(200, ['estado' => 'ok', 'pedidos' => $pedidos]);
} catch (PDOException $e) {
    responder(500, ['estado' => 'error', 'mensaje' => 'Error al consultar el historial']);
}
