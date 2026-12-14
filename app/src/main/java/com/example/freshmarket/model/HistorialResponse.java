package com.example.freshmarket.model;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

/** Respuesta de GET /historial_pedidos.php: {"estado":"ok","pedidos":[...]} */
public class HistorialResponse extends RespuestaApi {

    @SerializedName("pedidos")
    private List<Pedido> pedidos;

    public List<Pedido> getPedidos() {
        return pedidos != null ? pedidos : Collections.emptyList();
    }
}
