package com.example.freshmarket.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.NonNull;

import com.example.freshmarket.model.ItemCarrito;

import java.util.ArrayList;
import java.util.List;

/** CRUD de la tabla carrito_local. */
public class CarritoDao {

    private final FreshMarketDbHelper helper;

    public CarritoDao(@NonNull Context context) {
        helper = FreshMarketDbHelper.get(context);
    }

    /**
     * INSERT si el producto no está en el carrito, o UPDATE sumando la cantidad.
     * Nunca supera stockMax. Devuelve las unidades añadidas de verdad (0 si ya
     * estaba al máximo).
     */
    public int anadir(int productoId, String nombre, double precio, String imagenUrl,
                      int cantidad, int stockMax) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int previa = 0;
        boolean existe;
        try (Cursor c = db.rawQuery("SELECT cantidad FROM " + FreshMarketDbHelper.T_CARRITO
                + " WHERE producto_id = ?", new String[]{String.valueOf(productoId)})) {
            existe = c.moveToFirst();
            if (existe) previa = c.getInt(0);
        }
        int nueva = Math.min(previa + cantidad, stockMax);
        if (nueva <= previa) {
            return 0;
        }
        if (existe) {
            actualizarCantidad(productoId, nueva);
        } else {
            ContentValues v = new ContentValues();
            v.put("producto_id", productoId);
            v.put("nombre", nombre);
            v.put("precio", precio);
            v.put("cantidad", nueva);
            v.put("imagen_url", imagenUrl);
            db.insert(FreshMarketDbHelper.T_CARRITO, null, v);
        }
        return nueva - previa;
    }

    /** Vuelve a insertar una línea borrada (para "Deshacer"). */
    public void restaurar(@NonNull ItemCarrito item) {
        anadir(item.getProductoId(), item.getNombre(), item.getPrecio(), item.getImagenUrl(),
                item.getCantidad(), Integer.MAX_VALUE);
    }

    /** SELECT * para pintar el carrito, en el orden en que se añadieron. */
    @NonNull
    public List<ItemCarrito> obtenerTodos() {
        List<ItemCarrito> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT id_local, producto_id, nombre, precio, cantidad, imagen_url FROM "
                        + FreshMarketDbHelper.T_CARRITO + " ORDER BY id_local", null)) {
            while (c.moveToNext()) {
                lista.add(new ItemCarrito(c.getLong(0), c.getInt(1), c.getString(2),
                        c.getDouble(3), c.getInt(4), c.getString(5)));
            }
        }
        return lista;
    }

    public void actualizarCantidad(int productoId, int cantidad) {
        ContentValues v = new ContentValues();
        v.put("cantidad", cantidad);
        helper.getWritableDatabase().update(FreshMarketDbHelper.T_CARRITO, v,
                "producto_id = ?", new String[]{String.valueOf(productoId)});
    }

    public void eliminar(int productoId) {
        helper.getWritableDatabase().delete(FreshMarketDbHelper.T_CARRITO,
                "producto_id = ?", new String[]{String.valueOf(productoId)});
    }

    /** DELETE global tras confirmar el pedido. */
    public void vaciar() {
        helper.getWritableDatabase().delete(FreshMarketDbHelper.T_CARRITO, null, null);
    }

    /** Suma de unidades, para el badge del menú. */
    public int totalUnidades() {
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(cantidad), 0) FROM " + FreshMarketDbHelper.T_CARRITO, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }
}
