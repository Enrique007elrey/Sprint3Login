<?php
// Conexión común a la base de datos. La incluyen todos los demás scripts.
header('Content-Type: application/json; charset=UTF-8');

/** Envía una respuesta JSON con el código HTTP indicado y termina el script. */
function responder(int $codigo, array $datos): void
{
    http_response_code($codigo);
    echo json_encode($datos, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

try {
    $pdo = new PDO('mysql:host=localhost;dbname=freshmarket_db;charset=utf8mb4', 'root', '');
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
    $pdo->setAttribute(PDO::ATTR_DEFAULT_FETCH_MODE, PDO::FETCH_ASSOC);
} catch (PDOException $e) {
    responder(500, ['estado' => 'error', 'mensaje' => 'No se pudo conectar a la BBDD']);
}
