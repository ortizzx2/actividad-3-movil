package com.example.freshmarket.model;

import com.google.gson.annotations.SerializedName;

/** Una línea del pedido que se envía en POST /crear_pedido.php. */
public class LineaPedidoRequest {

    @SerializedName("producto_id")
    private final int productoId;

    @SerializedName("cantidad")
    private final int cantidad;

    @SerializedName("precio_unitario")
    private final double precioUnitario;

    public LineaPedidoRequest(int productoId, int cantidad, double precioUnitario) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public int getProductoId() {
        return productoId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }
}
