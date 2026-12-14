package com.example.freshmarket.network;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.freshmarket.R;
import com.example.freshmarket.model.RespuestaApi;
import com.example.freshmarket.util.PermisoRedLocal;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

import okhttp3.ResponseBody;
import retrofit2.Response;

/** Traduce los fallos de red y de la API a mensajes comprensibles. */
public final class ErroresRed {

    private static final String TAG = "FreshMarketRed";

    private ErroresRed() {
    }

    /** Fallo antes de recibir respuesta: sin red, servidor apagado, timeout, JSON inválido... */
    @NonNull
    public static String mensaje(@NonNull Context ctx, @NonNull Throwable t) {
        Log.w(TAG, "Fallo de red", t);
        if (t instanceof IOException && PermisoRedLocal.falta(ctx)) {
            return ctx.getString(R.string.error_permiso_red_local);
        }
        if (t instanceof SocketTimeoutException) {
            // "failed to connect": ni siquiera se abrió la conexión (XAMPP apagado o IP errónea)
            String detalle = t.getMessage();
            return ctx.getString(detalle != null && detalle.startsWith("failed to connect")
                    ? R.string.error_servidor_no_disponible
                    : R.string.error_timeout);
        }
        if (t instanceof ConnectException || t instanceof NoRouteToHostException) {
            return ctx.getString(R.string.error_servidor_no_disponible);
        }
        if (t instanceof UnknownHostException) {
            return ctx.getString(R.string.error_sin_conexion);
        }
        if (t instanceof JsonParseException || t.getCause() instanceof JsonParseException
                || t instanceof IllegalStateException) {
            return ctx.getString(R.string.error_respuesta_invalida);
        }
        if (t instanceof IOException) {
            return ctx.getString(R.string.error_sin_conexion);
        }
        return ctx.getString(R.string.error_inesperado);
    }

    /** El servidor respondió, pero con error HTTP o con {"estado":"error"}. */
    @NonNull
    public static String mensaje(@NonNull Context ctx, @NonNull Response<?> response) {
        // 1) Si el cuerpo trae {"mensaje": "..."} se muestra tal cual (viene del PHP)
        Object cuerpo = response.body();
        if (cuerpo instanceof RespuestaApi && ((RespuestaApi) cuerpo).getMensaje() != null) {
            return ((RespuestaApi) cuerpo).getMensaje();
        }
        String delError = leerMensajeDeError(response.errorBody());
        if (delError != null) {
            return delError;
        }
        // 2) Si no, un mensaje genérico según el código HTTP
        int codigo = response.code();
        Log.w(TAG, "Respuesta HTTP " + codigo + " sin mensaje");
        if (codigo == 404) {
            return ctx.getString(R.string.error_endpoint_no_encontrado);
        }
        if (codigo >= 500) {
            return ctx.getString(R.string.error_servidor, codigo);
        }
        if (response.isSuccessful()) {
            return ctx.getString(R.string.error_respuesta_invalida);
        }
        return ctx.getString(R.string.error_http, codigo);
    }

    private static String leerMensajeDeError(ResponseBody errorBody) {
        if (errorBody == null) {
            return null;
        }
        try {
            RespuestaApi r = ApiClient.getGson().fromJson(errorBody.charStream(), RespuestaApi.class);
            return r != null ? r.getMensaje() : null;
        } catch (RuntimeException e) {
            return null; // El cuerpo no era JSON (p. ej. página de error de Apache)
        } finally {
            errorBody.close();
        }
    }
}
