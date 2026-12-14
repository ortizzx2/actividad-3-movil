package com.example.freshmarket.util;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

/**
 * Android 17 (API 37) exige el permiso en tiempo de ejecución ACCESS_LOCAL_NETWORK
 * para conectar con equipos de la red local. Sin él, la conexión con XAMPP en
 * http://10.0.2.2 (emulador) o en la IP del PC acaba en timeout.
 */
public final class PermisoRedLocal {

    public static final String PERMISO = "android.permission.ACCESS_LOCAL_NETWORK";
    private static final int API_ANDROID_17 = 37;

    private PermisoRedLocal() {
    }

    /** true si el sistema lo exige y todavía no se ha concedido. */
    public static boolean falta(@NonNull Context context) {
        return Build.VERSION.SDK_INT >= API_ANDROID_17
                && ContextCompat.checkSelfPermission(context, PERMISO) != PackageManager.PERMISSION_GRANTED;
    }
}
