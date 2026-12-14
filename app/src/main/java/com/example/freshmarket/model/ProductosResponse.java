package com.example.freshmarket.model;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

/** Respuesta de GET /productos.php: {"estado":"ok","productos":[...]} */
public class ProductosResponse extends RespuestaApi {

    @SerializedName("productos")
    private List<Producto> productos;

    public List<Producto> getProductos() {
        return productos != null ? productos : Collections.emptyList();
    }
}
