<?php
/**
 * GET /historial_pedidos.php
 *   Parámetro opcional: ?cliente=Laura   (filtra por nombre, contiene)
 *
 * Devuelve los pedidos ordenados por fecha descendente con sus líneas:
 * {
 *   "estado": "ok",
 *   "pedidos": [
 *     {
 *       "id": 7, "cliente_nombre": "...", "direccion": "...",
 *       "total": 5.71, "fecha_pedido": "2026-12-14 18:05:12",
 *       "num_articulos": 3,
 *       "lineas": [
 *         { "producto_id": 1, "nombre": "Leche Entera 1L", "imagen_url": "http://...",
 *           "cantidad": 2, "precio_unitario": 1.15, "subtotal": 2.30 }
 *       ]
 *     }
 *   ]
 * }
 */
require_once __DIR__ . '/db.php';

exigirMetodo('GET');

$cliente = trim((string)($_GET['cliente'] ?? ''));

try {
    $pdo = conectar();

    // ---------- Cabeceras ----------
    $sql    = 'SELECT p.id, p.cliente_nombre, p.direccion, p.total, p.fecha_pedido,
                      COALESCE(SUM(l.cantidad), 0) AS num_articulos
               FROM pedidos p
               LEFT JOIN lineas_pedido l ON l.pedido_id = p.id';
    $params = [];
    if ($cliente !== '') {
        $sql .= ' WHERE p.cliente_nombre LIKE :cliente';
        $params[':cliente'] = '%' . addcslashes($cliente, '%_\\') . '%';
    }
    $sql .= ' GROUP BY p.id, p.cliente_nombre, p.direccion, p.total, p.fecha_pedido
              ORDER BY p.fecha_pedido DESC, p.id DESC';

    $stmt = $pdo->prepare($sql);
    $stmt->execute($params);

    $pedidos = [];
    foreach ($stmt as $fila) {
        $id = (int)$fila['id'];
        $pedidos[$id] = [
            'id'             => $id,
            'cliente_nombre' => $fila['cliente_nombre'],
            'direccion'      => $fila['direccion'],
            'total'          => (float)$fila['total'],
            'fecha_pedido'   => $fila['fecha_pedido'],
            'num_articulos'  => (int)$fila['num_articulos'],
            'lineas'         => [],
        ];
    }

    // ---------- Líneas de detalle (una sola consulta para todos) ----------
    if ($pedidos) {
        $ids        = array_keys($pedidos);
        $marcadores = implode(',', array_fill(0, count($ids), '?'));
        $stmt = $pdo->prepare(
            "SELECT l.pedido_id, l.producto_id, pr.nombre, pr.imagen_url, l.cantidad, l.precio_unitario
             FROM lineas_pedido l
             JOIN productos pr ON pr.id = l.producto_id
             WHERE l.pedido_id IN ($marcadores)
             ORDER BY l.id"
        );
        $stmt->execute($ids);
        foreach ($stmt as $l) {
            $cantidad = (int)$l['cantidad'];
            $precio   = (float)$l['precio_unitario'];
            $pedidos[(int)$l['pedido_id']]['lineas'][] = [
                'producto_id'     => (int)$l['producto_id'],
                'nombre'          => $l['nombre'],
                'imagen_url'      => urlImagen($l['imagen_url']),
                'cantidad'        => $cantidad,
                'precio_unitario' => $precio,
                'subtotal'        => dinero($precio * $cantidad),
            ];
        }
    }

    responder(200, ['estado' => 'ok', 'pedidos' => array_values($pedidos)]);
} catch (PDOException $e) {
    error_log('FreshMarket historial_pedidos.php: ' . $e->getMessage());
    responderError(500, 'Error al consultar el historial de pedidos.');
}
