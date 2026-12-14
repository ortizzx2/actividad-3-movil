# Actividad 3 Móvil · FreshMarket App

Aplicación Android (Java) de tienda online y gestión de pedidos para la cadena de supermercados FreshMarket. Combina RecyclerView, navegación con Fragments, SQLite y una API REST hecha con PHP 8, MySQL y JSON.

## Estructura del repositorio

```
app/                     Proyecto Android Studio (módulo :app)
  src/main/java/com/example/freshmarket/
    MainActivity.java        BottomNavigationView + FragmentContainerView
    model/                   Producto, Pedido, LineaPedido, PedidoRequest...
    network/                 ApiService, ApiClient (Retrofit + Gson), ApiCallback, ErroresRed
    ui/fragments/            PedidosFragment, DetallePedidoBottomSheet...
    ui/adapters/             PedidosAdapter, LineasPedidoAdapter
    util/                    Formatos (precios en € y fechas)
backend_php/             API PHP + freshmarket_db.sql + imágenes de productos
```

## Reparto del trabajo

| Rama | Persona | Contenido |
|---|---|---|
| `rama/edgar` | Edgar | Base de datos MySQL, API PHP con PDO, capa de red (Retrofit + Gson), historial de pedidos con su detalle en un BottomSheet, Manifest, Gradle y la guía de instalación de la memoria |
| `rama/isaac` | Isaac | CatalogoFragment, CarritoFragment, SQLite (FreshMarketDbHelper), navegación y favoritos |

## Instalación rápida

1. Copia la carpeta `backend_php` a `C:\xampp\htdocs\freshmarket_api`.
2. Arranca Apache y MySQL en XAMPP e importa `freshmarket_db.sql` en phpMyAdmin.
3. Abre el proyecto en Android Studio y ejecútalo en el emulador. La app usa `http://10.0.2.2/freshmarket_api/`; la URL se cambia en `app/build.gradle.kts` (`API_BASE_URL`).
4. En Android 17 (API 37), acepta el permiso de red local (dispositivos cercanos) al abrir la app. Sin él no se puede conectar con XAMPP.

## Integración para la rama de Isaac

La capa de red ya está lista para el catálogo y el carrito:

```java
// Catálogo: GET productos.php (categoría y búsqueda opcionales, null = sin filtro)
ApiClient.getService().getProductos(null, null)
        .enqueue(new ApiCallback<ProductosResponse>(requireContext()) {
            @Override public void onExito(@NonNull ProductosResponse r) {
                if (getView() == null) return;
                adapter.submitList(r.getProductos());
            }
            @Override public void onError(@NonNull String mensaje) {
                if (getView() == null) return;
                Snackbar.make(requireView(), mensaje, Snackbar.LENGTH_LONG).show();
            }
        });

// Carrito: POST crear_pedido.php
PedidoRequest pedido = new PedidoRequest(nombre, direccion, totalConIva);
for (ItemCarrito item : itemsSqlite) {
    pedido.addLinea(item.getProductoId(), item.getCantidad(), item.getPrecio());
}
ApiClient.getService().crearPedido(pedido)
        .enqueue(new ApiCallback<CrearPedidoResponse>(requireContext()) {
            @Override public void onExito(@NonNull CrearPedidoResponse r) {
                // vaciar carrito_local y mostrar r.getPedidoId() / r.getTotal()
            }
            @Override public void onError(@NonNull String mensaje) { /* mostrar mensaje */ }
        });
```

- `ApiCallback` nunca lanza excepciones. Si XAMPP está apagado, no hay red o la respuesta no es JSON válido, llega a `onError` con un mensaje ya traducido (textos `error_*` en `strings.xml`).
- Cancela la `Call` en `onDestroyView()`, como hace `PedidosFragment`.
- El servidor recalcula el total con los precios de la base de datos más el IVA del 10 % y lo devuelve en `getTotal()`.
- `Formatos.precio(2.45)` devuelve `"2,45 €"`. Glide ya está en las dependencias para las imágenes.
- En `MainActivity`, sustituye `SeccionPendienteFragment` por `CatalogoFragment` y `CarritoFragment`.

## Endpoints

| Método | Endpoint | Entrada | Respuesta |
|---|---|---|---|
| GET | `productos.php` | `?categoria=Lácteos`, `?q=leche` (opcionales) | `{"estado":"ok","productos":[...]}`, solo productos con stock > 0 |
| POST | `crear_pedido.php` | JSON con `cliente_nombre`, `direccion`, `total` y `lineas[]` | `201 {"estado":"ok","pedido_id":7,"base_imponible":..,"iva":..,"total":..}` |
| GET | `historial_pedidos.php` | `?cliente=Nombre` (opcional) | `{"estado":"ok","pedidos":[{..., "num_articulos":3, "lineas":[...]}]}` |

Los errores siempre devuelven `{"estado":"error","mensaje":"..."}` con su código HTTP: 400 (JSON inválido), 404 (producto inexistente), 405 (método no permitido), 409 (stock insuficiente), 422 (datos no válidos) o 500 (error de servidor o de base de datos).
