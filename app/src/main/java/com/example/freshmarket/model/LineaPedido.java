package com.example.freshmarket.model;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

/** Línea de detalle de un pedido del historial. */
public class LineaPedido implements Serializable {

    @SerializedName("producto_id")
    private int productoId;

    @SerializedName("nombre")
    private String nombre;

    @SerializedName("imagen_url")
    private String imagenUrl;

    @SerializedName("cantidad")
    private int cantidad;

    @SerializedName("precio_unitario")
    private double precioUnitario;

    @SerializedName("subtotal")
    private double subtotal;

    public int getProductoId() {
        return productoId;
    }

    public String getNombre() {
        return nombre;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public double getSubtotal() {
        return subtotal;
    }
}
