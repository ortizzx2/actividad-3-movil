# Actividad 3 Móvil · FreshMarket App

Aplicación Android (Java) de tienda online y gestión de pedidos para la cadena de supermercados FreshMarket. Combina RecyclerView, navegación con Fragments, SQLite y una API REST hecha con PHP 8, MySQL y JSON.

## Estructura del repositorio

```
app/                     Proyecto Android Studio (módulo :app)
  src/main/java/com/example/freshmarket/
    MainActivity.java        BottomNavigationView (Catálogo, Carrito, Pedidos, Favoritos) + FragmentContainerView
    model/                   Producto, ItemCarrito, Favorito, Pedido, LineaPedido, PedidoRequest...
    database/                FreshMarketDbHelper (freshmarket_local.db), CarritoDao, FavoritosDao
    network/                 ApiService, ApiClient (Retrofit + Gson), ApiCallback, ErroresRed
    ui/fragments/            CatalogoFragment, CarritoFragment, PedidosFragment, FavoritosFragment, DetallePedidoBottomSheet
    ui/adapters/             ProductoAdapter, CarritoAdapter, PedidosAdapter, LineasPedidoAdapter, FavoritoAdapter
    util/                    Formatos (precios en € y fechas), PermisoRedLocal
backend_php/             API PHP + freshmarket_db.sql + imágenes de productos
docs/                    Informes de cada parte
```

## Funcionalidades

- **Catálogo**: productos de la API con imagen (Glide), categoría, precio, stock y favorito; botones −/+ y Añadir, que guarda en SQLite y actualiza el badge del carrito. Buscador en tiempo real y filtro por categoría.
- **Carrito**: se lee de SQLite y se conserva al cerrar la app o sin conexión. −/+, papelera o deslizar (con Deshacer), resumen con base imponible, IVA del 10 % y total. Al confirmar pide nombre y dirección, envía el pedido a `crear_pedido.php`, muestra el número de pedido y vacía el carrito.
- **Pedidos**: historial desde `historial_pedidos.php` y detalle de cada pedido en un BottomSheet.
- **Favoritos** (ampliación): tabla `favoritos_local` en SQLite, con un toque se añaden al carrito.
- **Errores de red**: si XAMPP está apagado o no hay red, la app no se cierra: muestra el motivo con un botón de Reintentar y el carrito sigue disponible.

## Reparto del trabajo

| Rama | Persona | Contenido |
|---|---|---|
| `rama/edgar` | Edgar Ortiz | Base de datos MySQL, API PHP con PDO, capa de red (Retrofit + Gson), historial de pedidos con su detalle en un BottomSheet, Manifest y Gradle |
| `rama/isaac` | Isaac Trujillo | CatalogoFragment, CarritoFragment, SQLite (FreshMarketDbHelper), navegación y favoritos |

## Instalación rápida

1. Copia la carpeta `backend_php` a `C:\xampp\htdocs\freshmarket_api`.
2. Arranca Apache y MySQL en XAMPP e importa `freshmarket_db.sql` en phpMyAdmin.
3. Abre el proyecto en Android Studio y ejecútalo en el emulador. La app usa `http://10.0.2.2/freshmarket_api/`; la URL se cambia en `app/build.gradle.kts` (`API_BASE_URL`).
4. En Android 17 (API 37), acepta el permiso de red local (dispositivos cercanos) al abrir la app. Sin él no se puede conectar con XAMPP.

## Capa de red

- Todas las llamadas usan Retrofit con `enqueue` (fuera del hilo principal) y un `ApiCallback`, que nunca lanza excepciones: si XAMPP está apagado, no hay red o la respuesta no es JSON válido, llega a `onError` con un mensaje ya traducido (textos `error_*` en `strings.xml`).
- Los fragments cancelan su `Call` en `onDestroyView()`, salvo el envío del pedido, que debe terminar para vaciar el carrito.
- El servidor recalcula el total con los precios de la base de datos más el IVA del 10 % y lo devuelve en la respuesta.

## Endpoints

| Método | Endpoint | Entrada | Respuesta |
|---|---|---|---|
| GET | `productos.php` | `?categoria=Lácteos`, `?q=leche` (opcionales) | `{"estado":"ok","productos":[...]}`, solo productos con stock > 0 |
| POST | `crear_pedido.php` | JSON con `cliente_nombre`, `direccion`, `total` y `lineas[]` | `201 {"estado":"ok","pedido_id":7,"base_imponible":..,"iva":..,"total":..}` |
| GET | `historial_pedidos.php` | `?cliente=Nombre` (opcional) | `{"estado":"ok","pedidos":[{..., "num_articulos":3, "lineas":[...]}]}` |

Los errores siempre devuelven `{"estado":"error","mensaje":"..."}` con su código HTTP: 400 (JSON inválido), 404 (producto inexistente), 405 (método no permitido), 409 (stock insuficiente), 422 (datos no válidos) o 500 (error de servidor o de base de datos).
