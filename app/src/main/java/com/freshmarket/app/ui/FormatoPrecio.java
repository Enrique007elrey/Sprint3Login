package com.freshmarket.app.ui;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utilidad para mostrar precios en euros con formato español (por ejemplo "2,45 €").
 */
public final class FormatoPrecio {

    // Formato de moneda de España. (El constructor new Locale(...) está marcado como
    // obsoleto en Java 19+, pero sigue funcionando y es el más claro de leer.)
    @SuppressWarnings("deprecation")
    private static final NumberFormat FORMATO_EUROS =
            NumberFormat.getCurrencyInstance(new Locale("es", "ES"));

    private FormatoPrecio() { } // no se crean objetos de esta clase

    public static String euros(double cantidad) {
        return FORMATO_EUROS.format(cantidad);
    }
}
