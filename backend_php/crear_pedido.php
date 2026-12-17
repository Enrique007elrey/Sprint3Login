<?php
// POST crear_pedido.php
// Cuerpo JSON: {"cliente_nombre":"...","direccion":"...","total":5.19,
//               "lineas":[{"producto_id":1,"cantidad":2,"precio_unitario":1.15}]}
// Respuesta:   {"estado":"ok","pedido_id":7,"mensaje":"Pedido creado"}
require 'conexion.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    responder(405, ['estado' => 'error', 'mensaje' => 'Método no permitido']);
}

// 1. Leer el JSON del cuerpo de la petición
$datos = json_decode(file_get_contents('php://input'), true);
if (!is_array($datos)) {
    responder(400, ['estado' => 'error', 'mensaje' => 'El cuerpo no es un JSON válido']);
}

// 2. Validar los datos
$cliente   = trim($datos['cliente_nombre'] ?? '');
$direccion = trim($datos['direccion'] ?? '');
$total     = $datos['total'] ?? null;
$lineas    = $datos['lineas'] ?? null;

if ($cliente === '') {
    responder(400, ['estado' => 'error', 'mensaje' => 'Falta el nombre del cliente']);
}
if (!is_array($lineas) || count($lineas) === 0) {
    responder(400, ['estado' => 'error', 'mensaje' => 'El pedido no tiene productos']);
}
if (!is_numeric($total) || $total < 0) {
    responder(400, ['estado' => 'error', 'mensaje' => 'Total no válido']);
}
foreach ($lineas as $linea) {
    if (!isset($linea['producto_id'], $linea['cantidad'], $linea['precio_unitario'])
        || (int)$linea['cantidad'] < 1
        || !is_numeric($linea['precio_unitario'])) {
        responder(400, ['estado' => 'error', 'mensaje' => 'Alguna línea del pedido no es válida']);
    }
}

try {
    // 3. Transacción: o se guarda todo o no se guarda nada
    $pdo->beginTransaction();

    // 4. Cabecera del pedido
    $stmt = $pdo->prepare('INSERT INTO pedidos (cliente_nombre, direccion, total) VALUES (?, ?, ?)');
    $stmt->execute([$cliente, $direccion, round((float)$total, 2)]);
    $pedidoId = (int)$pdo->lastInsertId();

    // 5. Líneas y descuento de stock
    $insertLinea = $pdo->prepare(
        'INSERT INTO lineas_pedido (pedido_id, producto_id, cantidad, precio_unitario) VALUES (?, ?, ?, ?)'
    );
    $restarStock = $pdo->prepare(
        'UPDATE productos SET stock = stock - ? WHERE id = ? AND stock >= ?'
    );
    $nombreProducto = $pdo->prepare('SELECT nombre FROM productos WHERE id = ?');

    foreach ($lineas as $linea) {
        $productoId = (int)$linea['producto_id'];
        $cantidad   = (int)$linea['cantidad'];
        $precio     = round((float)$linea['precio_unitario'], 2);

        // Primero el stock: si no hay suficiente (o el producto no existe), no se actualiza ninguna fila
        $restarStock->execute([$cantidad, $productoId, $cantidad]);
        if ($restarStock->rowCount() === 0) {
            $nombreProducto->execute([$productoId]);
            $nombre = $nombreProducto->fetchColumn();
            throw new RuntimeException($nombre
                ? "No hay stock suficiente de $nombre"
                : "El producto $productoId no existe");
        }

        $insertLinea->execute([$pedidoId, $productoId, $cantidad, $precio]);
    }

    // 6. Todo bien: confirmamos
    $pdo->commit();
    responder(201, ['estado' => 'ok', 'pedido_id' => $pedidoId, 'mensaje' => 'Pedido creado']);

} catch (RuntimeException $e) {
    // Error de negocio (stock): deshacemos y avisamos con un 409 (conflicto)
    if ($pdo->inTransaction()) $pdo->rollBack();
    responder(409, ['estado' => 'error', 'mensaje' => $e->getMessage()]);

} catch (PDOException $e) {
    if ($pdo->inTransaction()) $pdo->rollBack();
    responder(500, ['estado' => 'error', 'mensaje' => 'No se pudo guardar el pedido']);
}
