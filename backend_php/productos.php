<?php
/**
 * GET /productos.php
 *   Parámetros opcionales:
 *     ?categoria=Lácteos   filtra por categoría exacta
 *     ?q=leche             busca por nombre (contiene)
 *   Devuelve solo los productos con stock > 0.
 */
require_once __DIR__ . '/db.php';

exigirMetodo('GET');

$categoria = trim((string)($_GET['categoria'] ?? ''));
$busqueda  = trim((string)($_GET['q'] ?? ''));

$sql    = 'SELECT id, nombre, descripcion, categoria, precio, stock, imagen_url
           FROM productos
           WHERE stock > 0';
$params = [];

if ($categoria !== '') {
    $sql .= ' AND categoria = :categoria';
    $params[':categoria'] = $categoria;
}
if ($busqueda !== '') {
    $sql .= ' AND nombre LIKE :q';
    $params[':q'] = '%' . addcslashes($busqueda, '%_\\') . '%';
}
$sql .= ' ORDER BY categoria, nombre';

try {
    $stmt = conectar()->prepare($sql);
    $stmt->execute($params);

    $productos = [];
    foreach ($stmt as $fila) {
        $productos[] = [
            'id'          => (int)$fila['id'],
            'nombre'      => $fila['nombre'],
            'descripcion' => $fila['descripcion'],
            'categoria'   => $fila['categoria'],
            'precio'      => (float)$fila['precio'],
            'stock'       => (int)$fila['stock'],
            'imagen_url'  => urlImagen($fila['imagen_url']),
        ];
    }

    responder(200, ['estado' => 'ok', 'productos' => $productos]);
} catch (PDOException $e) {
    error_log('FreshMarket productos.php: ' . $e->getMessage());
    responderError(500, 'Error al consultar el catálogo de productos.');
}
