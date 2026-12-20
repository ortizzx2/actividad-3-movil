package com.example.freshmarket.model;

import java.util.Objects;

/** Fila de la tabla SQLite favoritos_local (opcional del enunciado). */
public class Favorito {

    private final int productoId;
    private final String nombre;
    private final double precio;
    private final String categoria;
    private final String imagenUrl;

    public Favorito(int productoId, String nombre, double precio, String categoria, String imagenUrl) {
        this.productoId = productoId;
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
        this.imagenUrl = imagenUrl;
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

    public String getCategoria() {
        return categoria;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Favorito)) return false;
        Favorito otro = (Favorito) o;
        return productoId == otro.productoId && Double.compare(precio, otro.precio) == 0
                && Objects.equals(nombre, otro.nombre) && Objects.equals(categoria, otro.categoria)
                && Objects.equals(imagenUrl, otro.imagenUrl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productoId, nombre, precio, categoria, imagenUrl);
    }
}
