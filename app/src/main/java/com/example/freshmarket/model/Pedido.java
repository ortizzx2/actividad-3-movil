package com.example.freshmarket.model;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/** Pedido del historial (GET /historial_pedidos.php). */
public class Pedido implements Serializable {

    @SerializedName("id")
    private int id;

    @SerializedName("cliente_nombre")
    private String clienteNombre;

    @SerializedName("direccion")
    private String direccion;

    @SerializedName("total")
    private double total;

    @SerializedName("fecha_pedido")
    private String fechaPedido;

    @SerializedName("num_articulos")
    private int numArticulos;

    @SerializedName("lineas")
    private List<LineaPedido> lineas;

    public int getId() {
        return id;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public double getTotal() {
        return total;
    }

    /** Fecha en formato MySQL: "yyyy-MM-dd HH:mm:ss". */
    public String getFechaPedido() {
        return fechaPedido;
    }

    public int getNumArticulos() {
        return numArticulos;
    }

    public List<LineaPedido> getLineas() {
        return lineas != null ? lineas : Collections.emptyList();
    }

    /** Suma de los subtotales de las líneas (importe sin IVA). */
    public double getBaseImponible() {
        double base = 0;
        for (LineaPedido linea : getLineas()) {
            base += linea.getSubtotal();
        }
        return Math.round(base * 100.0) / 100.0;
    }

    /** IVA del pedido: diferencia entre el total guardado y la base imponible. */
    public double getIva() {
        return Math.round((total - getBaseImponible()) * 100.0) / 100.0;
    }
}
