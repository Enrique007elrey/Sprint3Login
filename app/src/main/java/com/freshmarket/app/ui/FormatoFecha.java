package com.freshmarket.app.ui;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Pasa la fecha de MySQL ("2026-11-30 16:20:00") a formato español ("30/11/2026 16:20").
 */
public final class FormatoFecha {

    private FormatoFecha() { } // no se crean objetos de esta clase

    public static String legible(String fechaMysql) {
        if (fechaMysql == null || fechaMysql.isEmpty()) return "";
        // SimpleDateFormat no es seguro entre hilos: creamos uno en cada llamada
        SimpleDateFormat entrada = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT);
        SimpleDateFormat salida = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.ROOT);
        try {
            Date fecha = entrada.parse(fechaMysql);
            return fecha != null ? salida.format(fecha) : fechaMysql;
        } catch (ParseException e) {
            return fechaMysql; // si viene en otro formato, la mostramos tal cual
        }
    }
}
