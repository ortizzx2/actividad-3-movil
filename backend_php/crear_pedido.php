<?php
/**
 * POST /crear_pedido.php   (Content-Type: application/json)
 *
 * Cuerpo esperado:
 * {
 *   "cliente_nombre": "Laura Martínez",
 *   "direccion": "Calle Mayor 14, 3ºB",
 *   "total": 5.71,
 *   "lineas": [
 *     { "producto_id": 1, "cantidad": 2, "precio_unitario": 1.15 },
 *     { "producto_id": 5, "cantidad": 1, "precio_unitario": 2.89 }
 *   ]
 * }
 *
 * En una única transacción:
 *   1. Bloquea las filas de los productos pedidos (SELECT ... FOR UPDATE).
 *   2. Comprueba que existen y que hay stock suficiente.
 *   3. Inserta la cabecera en "pedidos".
 *   4. Inserta cada línea en "lineas_pedido".
 *   5. Descuenta el stock en "productos".
 * Si algo falla se hace ROLLBACK y no se guarda nada.
 *
 * El precio de cada línea se toma de la BBDD (no del cliente) y el total se
 * recalcula en el servidor: suma de líneas + IVA del 10 %.
 *
 * Respuesta 201:
 *   {"estado":"ok","mensaje":"...","pedido_id":7,"base_imponible":5.19,"iva":0.52,"total":5.71}
 */
require_once __DIR__ . '/db.php';

exigirMetodo('POST');

// ---------- 1. Leer y validar el JSON ----------
$entrada = json_decode(file_get_contents('php://input'), true, 32, JSON_INVALID_UTF8_SUBSTITUTE);
if (!is_array($entrada)) {
    responderError(400, 'El cuerpo de la petición debe ser un JSON válido.');
}

$cliente   = trim((string)($entrada['cliente_nombre'] ?? ''));
$direccion = trim((string)($entrada['direccion'] ?? ''));
$lineas    = $entrada['lineas'] ?? null;

if ($cliente === '' || mb_strlen($cliente) > 100) {
    responderError(422, 'El nombre del cliente es obligatorio (máx. 100 caracteres).');
}
if ($direccion === '' || mb_strlen($direccion) > 200) {
    responderError(422, 'La dirección es obligatoria (máx. 200 caracteres).');
}
if (!is_array($lineas) || count($lineas) === 0) {
    responderError(422, 'El pedido debe contener al menos una línea de producto.');
}

// Agrupa las cantidades por producto (por si llega el mismo producto dos veces)
$cantidades = [];
foreach ($lineas as $i => $linea) {
    $productoId = filter_var($linea['producto_id'] ?? null, FILTER_VALIDATE_INT, ['options' => ['min_range' => 1]]);
    $cantidad   = filter_var($linea['cantidad'] ?? null, FILTER_VALIDATE_INT, ['options' => ['min_range' => 1, 'max_range' => 999]]);
    if ($productoId === false || $cantidad === false) {
        responderError(422, 'La línea ' . ($i + 1) . ' tiene un producto_id o una cantidad no válidos.');
    }
    $cantidades[$productoId] = ($cantidades[$productoId] ?? 0) + $cantidad;
}

// ---------- 2. Transacción ----------
$pdo = conectar();
try {
    $pdo->beginTransaction();

    // Bloquea los productos implicados hasta el COMMIT
    $ids          = array_keys($cantidades);
    $marcadores   = implode(',', array_fill(0, count($ids), '?'));
    $stmt = $pdo->prepare("SELECT id, nombre, precio, stock FROM productos WHERE id IN ($marcadores) FOR UPDATE");
    $stmt->execute($ids);
    $productos = [];
    foreach ($stmt as $fila) {
        $productos[(int)$fila['id']] = $fila;
    }

    $base = 0.0;
    foreach ($cantidades as $productoId => $cantidad) {
        if (!isset($productos[$productoId])) {
            $pdo->rollBack();
            responderError(404, "El producto con id $productoId no existe.");
        }
        $p = $productos[$productoId];
        if ((int)$p['stock'] < $cantidad) {
            $pdo->rollBack();
            responderError(409, sprintf(
                'Stock insuficiente de "%s": quedan %d y se piden %d.',
                $p['nombre'], (int)$p['stock'], $cantidad
            ));
        }
        $base += (float)$p['precio'] * $cantidad;
    }

    $base  = dinero($base);
    $iva   = dinero($base * IVA);
    $total = dinero($base + $iva);

    // Cabecera del pedido
    $stmt = $pdo->prepare('INSERT INTO pedidos (cliente_nombre, direccion, total) VALUES (:cliente, :direccion, :total)');
    $stmt->execute([':cliente' => $cliente, ':direccion' => $direccion, ':total' => $total]);
    $pedidoId = (int)$pdo->lastInsertId();

    // Líneas + descuento de stock
    $insLinea = $pdo->prepare(
        'INSERT INTO lineas_pedido (pedido_id, producto_id, cantidad, precio_unitario)
         VALUES (:pedido, :producto, :cantidad, :precio)'
    );
    $updStock = $pdo->prepare(
        'UPDATE productos SET stock = stock - :cantidad WHERE id = :producto AND stock >= :minimo'
    );
    foreach ($cantidades as $productoId => $cantidad) {
        $insLinea->execute([
            ':pedido'   => $pedidoId,
            ':producto' => $productoId,
            ':cantidad' => $cantidad,
            ':precio'   => $productos[$productoId]['precio'],
        ]);
        $updStock->execute([':cantidad' => $cantidad, ':producto' => $productoId, ':minimo' => $cantidad]);
        if ($updStock->rowCount() !== 1) {
            throw new RuntimeException("No se pudo descontar el stock del producto $productoId.");
        }
    }

    $pdo->commit();

    responder(201, [
        'estado'         => 'ok',
        'mensaje'        => "Pedido #$pedidoId registrado correctamente.",
        'pedido_id'      => $pedidoId,
        'base_imponible' => $base,
        'iva'            => $iva,
        'total'          => $total,
    ]);
} catch (Throwable $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    error_log('FreshMarket crear_pedido.php: ' . $e->getMessage());
    responderError(500, 'No se pudo registrar el pedido. Inténtalo de nuevo.');
}
