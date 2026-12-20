package com.example.freshmarket.model;

import androidx.annotation.NonNull;

import java.util.Objects;

/** Fila de la tabla SQLite carrito_local. */
public class ItemCarrito {

    private final long idLocal;
    private final int productoId;
    private final String nombre;
    private final double precio;
    private final int cantidad;
    private final String imagenUrl;

    public ItemCarrito(long idLocal, int productoId, String nombre, double precio,
                       int cantidad, String imagenUrl) {
        this.idLocal = idLocal;
        this.productoId = productoId;
        this.nombre = nombre;
        this.precio = precio;
        this.cantidad = cantidad;
        this.imagenUrl = imagenUrl;
    }

    public long getIdLocal() {
        return idLocal;
    }

    public int getProductoId() {
        return productoId;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public int getCantidad() {
        return cantidad;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    /** precio × cantidad (sin IVA). */
    public double getSubtotal() {
        return precio * cantidad;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ItemCarrito)) return false;
        ItemCarrito otro = (ItemCarrito) o;
        return idLocal == otro.idLocal && productoId == otro.productoId
                && Double.compare(precio, otro.precio) == 0 && cantidad == otro.cantidad
                && Objects.equals(nombre, otro.nombre) && Objects.equals(imagenUrl, otro.imagenUrl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idLocal, productoId, nombre, precio, cantidad, imagenUrl);
    }

    @NonNull
    @Override
    public String toString() {
        return cantidad + " × " + nombre;
    }
}
