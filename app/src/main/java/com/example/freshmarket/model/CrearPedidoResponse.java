package com.example.freshmarket.model;

import com.google.gson.annotations.SerializedName;

/**
 * Respuesta de POST /crear_pedido.php (HTTP 201):
 * {"estado":"ok","mensaje":"...","pedido_id":7,"base_imponible":5.19,"iva":0.52,"total":5.71}
 */
public class CrearPedidoResponse extends RespuestaApi {

    @SerializedName("pedido_id")
    private int pedidoId;

    @SerializedName("base_imponible")
    private double baseImponible;

    @SerializedName("iva")
    private double iva;

    @SerializedName("total")
    private double total;

    public int getPedidoId() {
        return pedidoId;
    }

    public double getBaseImponible() {
        return baseImponible;
    }

    public double getIva() {
        return iva;
    }

    public double getTotal() {
        return total;
    }
}
