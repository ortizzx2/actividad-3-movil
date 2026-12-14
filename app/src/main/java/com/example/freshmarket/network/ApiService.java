package com.example.freshmarket.network;

import com.example.freshmarket.model.CrearPedidoResponse;
import com.example.freshmarket.model.HistorialResponse;
import com.example.freshmarket.model.PedidoRequest;
import com.example.freshmarket.model.ProductosResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

/**
 * Endpoints de la API PHP (carpeta htdocs/freshmarket_api/ en XAMPP).
 * Los parámetros @Query a null no se envían.
 */
public interface ApiService {

    /** GET productos.php[?categoria=...][&q=...] — productos con stock &gt; 0. */
    @GET("productos.php")
    Call<ProductosResponse> getProductos(
            @Query("categoria") String categoria,
            @Query("q") String busqueda
    );

    /** POST crear_pedido.php — registra el pedido y descuenta el stock. */
    @POST("crear_pedido.php")
    Call<CrearPedidoResponse> crearPedido(@Body PedidoRequest pedido);

    /** GET historial_pedidos.php[?cliente=...] — pedidos por fecha descendente. */
    @GET("historial_pedidos.php")
    Call<HistorialResponse> getHistorialPedidos(@Query("cliente") String cliente);
}
