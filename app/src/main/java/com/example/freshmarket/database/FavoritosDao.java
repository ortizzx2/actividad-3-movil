package com.example.freshmarket.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.NonNull;

import com.example.freshmarket.model.Favorito;
import com.example.freshmarket.model.Producto;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** CRUD de la tabla favoritos_local. */
public class FavoritosDao {

    private final FreshMarketDbHelper helper;

    public FavoritosDao(@NonNull Context context) {
        helper = FreshMarketDbHelper.get(context);
    }

    public void anadir(@NonNull Producto p) {
        ContentValues v = new ContentValues();
        v.put("producto_id", p.getId());
        v.put("nombre", p.getNombre());
        v.put("precio", p.getPrecio());
        v.put("categoria", p.getCategoria());
        v.put("imagen_url", p.getImagenUrl());
        helper.getWritableDatabase().insertWithOnConflict(FreshMarketDbHelper.T_FAVORITOS,
                null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void quitar(int productoId) {
        helper.getWritableDatabase().delete(FreshMarketDbHelper.T_FAVORITOS,
                "producto_id = ?", new String[]{String.valueOf(productoId)});
    }

    /** Ids marcados, para pintar el corazón en el catálogo. */
    @NonNull
    public Set<Integer> ids() {
        Set<Integer> ids = new HashSet<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT producto_id FROM " + FreshMarketDbHelper.T_FAVORITOS, null)) {
            while (c.moveToNext()) ids.add(c.getInt(0));
        }
        return ids;
    }

    /** SELECT * para FavoritosFragment. */
    @NonNull
    public List<Favorito> obtenerTodos() {
        List<Favorito> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT producto_id, nombre, precio, categoria, imagen_url FROM "
                        + FreshMarketDbHelper.T_FAVORITOS + " ORDER BY nombre", null)) {
            while (c.moveToNext()) {
                lista.add(new Favorito(c.getInt(0), c.getString(1), c.getDouble(2),
                        c.getString(3), c.getString(4)));
            }
        }
        return lista;
    }
}
