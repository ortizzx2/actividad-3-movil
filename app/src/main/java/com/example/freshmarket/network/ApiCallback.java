package com.example.freshmarket.network;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.freshmarket.model.RespuestaApi;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Callback de Retrofit que reduce cada petición a dos casos:
 * {@link #onExito} con la respuesta "ok" o {@link #onError} con un mensaje listo
 * para mostrar al usuario. Nunca lanza excepciones, así que un servidor caído o
 * una respuesta rara no cierran la app.
 *
 * Retrofit (enqueue) hace la petición en segundo plano y llama a estos métodos
 * en el hilo principal. Si la llamada se cancela (p. ej. en onDestroyView) no se
 * llama a ninguno de los dos.
 */
public abstract class ApiCallback<T extends RespuestaApi> implements Callback<T> {

    private final Context appContext;

    protected ApiCallback(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
    }

    public abstract void onExito(@NonNull T respuesta);

    public abstract void onError(@NonNull String mensaje);

    @Override
    public final void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
        if (call.isCanceled()) {
            return;
        }
        T cuerpo = response.body();
        if (response.isSuccessful() && cuerpo != null && cuerpo.esOk()) {
            onExito(cuerpo);
        } else {
            onError(ErroresRed.mensaje(appContext, response));
        }
    }

    @Override
    public final void onFailure(@NonNull Call<T> call, @NonNull Throwable t) {
        if (call.isCanceled()) {
            return;
        }
        onError(ErroresRed.mensaje(appContext, t));
    }
}
