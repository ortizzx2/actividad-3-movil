package com.example.freshmarket.model;

import com.google.gson.annotations.SerializedName;

/**
 * Campos comunes a todas las respuestas de la API PHP:
 * {"estado": "ok" | "error", "mensaje": "..."}
 */
public class RespuestaApi {

    @SerializedName("estado")
    private String estado;

    @SerializedName("mensaje")
    private String mensaje;

    public String getEstado() {
        return estado;
    }

    public String getMensaje() {
        return mensaje;
    }

    public boolean esOk() {
        return "ok".equalsIgnoreCase(estado);
    }
}
