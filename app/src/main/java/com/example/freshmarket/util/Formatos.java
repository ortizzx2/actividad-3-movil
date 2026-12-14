package com.example.freshmarket.util;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Formatos de presentación compartidos (precios en euros y fechas). */
public final class Formatos {

    private static final Locale ES = Locale.forLanguageTag("es-ES");

    private Formatos() {
    }

    /** 2.45 → "2,45 €" */
    public static String precio(double importe) {
        NumberFormat formato = NumberFormat.getCurrencyInstance(ES);
        return formato.format(importe);
    }

    /** "2026-12-14 18:05:12" → "14/12/2026 · 18:05". Si no se puede leer, la devuelve tal cual. */
    public static String fecha(String fechaMysql) {
        if (fechaMysql == null) {
            return "";
        }
        SimpleDateFormat entrada = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", ES);
        SimpleDateFormat salida = new SimpleDateFormat("dd/MM/yyyy · HH:mm", ES);
        try {
            Date fecha = entrada.parse(fechaMysql);
            return fecha != null ? salida.format(fecha) : fechaMysql;
        } catch (ParseException e) {
            return fechaMysql;
        }
    }
}
