package com.example.freshmarket.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/**
 * Cuerpo JSON de POST /crear_pedido.php.
 *
 * <pre>
 * PedidoRequest pedido = new PedidoRequest("Laura Martínez", "Calle Mayor 14", total);
 * for (ItemCarrito item : carrito) {
 *     pedido.addLinea(item.getProductoId(), item.getCantidad(), item.getPrecio());
 * }
 * ApiClient.getService().crearPedido(pedido).enqueue(...);
 * </pre>
 *
 * El servidor recalcula el total con los precios de la BBDD + IVA 10 % y lo
 * devuelve en {@link CrearPedidoResponse#getTotal()}.
 */
public class PedidoRequest {

    @SerializedName("cliente_nombre")
    private final String clienteNombre;

    @SerializedName("direccion")
    private final String direccion;

    @SerializedName("total")
    private final double total;

    @SerializedName("lineas")
    private final List<LineaPedidoRequest> lineas = new ArrayList<>();

    public PedidoRequest(String clienteNombre, String direccion, double total) {
        this.clienteNombre = clienteNombre;
        this.direccion = direccion;
        this.total = total;
    }

    public PedidoRequest addLinea(int productoId, int cantidad, double precioUnitario) {
        lineas.add(new LineaPedidoRequest(productoId, cantidad, precioUnitario));
        return this;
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

    public List<LineaPedidoRequest> getLineas() {
        return lineas;
    }
}
