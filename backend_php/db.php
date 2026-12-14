<?php
/**
 * Utilidades comunes de la API: conexión PDO y respuestas JSON.
 */
require_once __DIR__ . '/config.php';

header('Content-Type: application/json; charset=UTF-8');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type');

if (($_SERVER['REQUEST_METHOD'] ?? '') === 'OPTIONS') {
    http_response_code(204);
    exit;
}

/** Envía una respuesta JSON con el código HTTP indicado y termina. */
function responder(int $codigoHttp, array $datos): void
{
    http_response_code($codigoHttp);
    echo json_encode($datos, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES | JSON_PRESERVE_ZERO_FRACTION);
    exit;
}

/** Respuesta de error homogénea: {"estado":"error","mensaje":"..."} */
function responderError(int $codigoHttp, string $mensaje): void
{
    responder($codigoHttp, ['estado' => 'error', 'mensaje' => $mensaje]);
}

/** Corta la petición si el método HTTP no es el esperado. */
function exigirMetodo(string $metodo): void
{
    if (($_SERVER['REQUEST_METHOD'] ?? '') !== $metodo) {
        header('Allow: ' . $metodo);
        responderError(405, "Método no permitido. Usa $metodo.");
    }
}

/** Devuelve una conexión PDO reutilizable (consultas preparadas reales). */
function conectar(): PDO
{
    static $pdo = null;
    if ($pdo !== null) {
        return $pdo;
    }
    $dsn = sprintf('mysql:host=%s;port=%d;dbname=%s;charset=%s', DB_HOST, DB_PORT, DB_NAME, DB_CHARSET);
    try {
        $pdo = new PDO($dsn, DB_USER, DB_PASS, [
            PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            PDO::ATTR_EMULATE_PREPARES   => false,
        ]);
    } catch (PDOException $e) {
        error_log('FreshMarket - error de conexión: ' . $e->getMessage());
        responderError(500, 'No se pudo conectar con la base de datos. ¿Está MySQL arrancado en XAMPP?');
    }
    return $pdo;
}

/**
 * Convierte una ruta relativa (img/leche.jpg) en una URL absoluta usando el
 * host con el que llegó la petición. Así la misma BBDD sirve para el emulador
 * (10.0.2.2) y para un móvil físico en la Wi-Fi (192.168.x.x).
 */
function urlImagen(?string $ruta): ?string
{
    if ($ruta === null || $ruta === '') {
        return null;
    }
    if (preg_match('#^https?://#i', $ruta)) {
        return $ruta;
    }
    $esquema = (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off') ? 'https' : 'http';
    $host    = $_SERVER['HTTP_HOST'] ?? 'localhost';
    $base    = rtrim(str_replace('\\', '/', dirname($_SERVER['SCRIPT_NAME'] ?? '/')), '/');
    $partes  = array_map('rawurlencode', explode('/', ltrim($ruta, '/')));
    return "$esquema://$host$base/" . implode('/', $partes);
}

/** Redondeo monetario a dos decimales. */
function dinero(float $valor): float
{
    return round($valor + 0.0, 2);
}
