package com.example.freshmarket.network;

import com.example.freshmarket.BuildConfig;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Punto único de acceso a Retrofit.
 * La URL base se define en app/build.gradle.kts (BuildConfig.API_BASE_URL).
 *
 * Uso: ApiClient.getService().getProductos(null, null).enqueue(callback);
 */
public final class ApiClient {

    private static volatile ApiService servicio;
    private static final Gson GSON = new GsonBuilder().create();

    private ApiClient() {
    }

    public static ApiService getService() {
        if (servicio == null) {
            synchronized (ApiClient.class) {
                if (servicio == null) {
                    servicio = crearRetrofit().create(ApiService.class);
                }
            }
        }
        return servicio;
    }

    /** Gson compartido (también se usa para leer los cuerpos de error). */
    public static Gson getGson() {
        return GSON;
    }

    private static Retrofit crearRetrofit() {
        OkHttpClient.Builder http = new OkHttpClient.Builder()
                // Timeouts cortos: si XAMPP está apagado el usuario lo sabe enseguida
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS);

        if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor log = new HttpLoggingInterceptor();
            log.setLevel(HttpLoggingInterceptor.Level.BODY);
            http.addInterceptor(log);
        }

        return new Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL)
                .client(http.build())
                .addConverterFactory(GsonConverterFactory.create(GSON))
                .build();
    }
}
