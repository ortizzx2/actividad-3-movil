package com.example.freshmarket.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.NonNull;

/**
 * Base de datos local freshmarket_local.db: carrito y favoritos persisten aunque
 * se cierre la app o no haya conexión. Una sola instancia para toda la app.
 */
public final class FreshMarketDbHelper extends SQLiteOpenHelper {

    public static final String DB_NOMBRE = "freshmarket_local.db";
    private static final int DB_VERSION = 1;

    public static final String T_CARRITO = "carrito_local";
    public static final String T_FAVORITOS = "favoritos_local";

    private static volatile FreshMarketDbHelper instancia;

    public static FreshMarketDbHelper get(@NonNull Context context) {
        if (instancia == null) {
            synchronized (FreshMarketDbHelper.class) {
                if (instancia == null) {
                    instancia = new FreshMarketDbHelper(context.getApplicationContext());
                }
            }
        }
        return instancia;
    }

    private FreshMarketDbHelper(Context context) {
        super(context, DB_NOMBRE, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_CARRITO + " ("
                + "id_local INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "producto_id INTEGER UNIQUE NOT NULL, "
                + "nombre TEXT NOT NULL, "
                + "precio REAL NOT NULL, "
                + "cantidad INTEGER NOT NULL, "
                + "imagen_url TEXT)");
        db.execSQL("CREATE TABLE " + T_FAVORITOS + " ("
                + "producto_id INTEGER PRIMARY KEY, "
                + "nombre TEXT NOT NULL, "
                + "precio REAL NOT NULL, "
                + "categoria TEXT, "
                + "imagen_url TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + T_CARRITO);
        db.execSQL("DROP TABLE IF EXISTS " + T_FAVORITOS);
        onCreate(db);
    }
}
