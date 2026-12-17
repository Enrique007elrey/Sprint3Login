package com.freshmarket.app.ui.fragments;

import com.freshmarket.app.model.Producto;

import java.util.ArrayList;
import java.util.List;

/**
 * Productos de ejemplo para probar la app sin servidor.
 * TODO: sustituir por la API de Pol (ApiClient.getService().getProductos(...)) y borrar esta clase.
 */
public final class DatosPrueba {

    private DatosPrueba() { }

    public static List<Producto> obtenerProductos() {
        List<Producto> lista = new ArrayList<>();
        lista.add(new Producto(1, "Manzanas Golden", "Bolsa de 1 kg", "Fruta", 2.45, 30, imagen("manzanas")));
        lista.add(new Producto(2, "Plátanos de Canarias", "Racimo de 1 kg", "Fruta", 2.10, 25, imagen("platanos")));
        lista.add(new Producto(3, "Tomates rama", "Bandeja de 500 g", "Verdura", 1.85, 20, imagen("tomates")));
        lista.add(new Producto(4, "Lechuga iceberg", "1 unidad", "Verdura", 0.95, 15, imagen("lechuga")));
        lista.add(new Producto(5, "Leche entera", "Brik de 1 L", "Lácteos", 0.99, 40, imagen("leche")));
        lista.add(new Producto(6, "Yogur natural", "Pack de 4", "Lácteos", 1.30, 18, imagen("yogur")));
        lista.add(new Producto(7, "Pan de barra", "250 g", "Panadería", 0.80, 12, imagen("pan")));
        lista.add(new Producto(8, "Pechuga de pollo", "Bandeja de 500 g", "Carne", 4.60, 10, imagen("pollo")));
        lista.add(new Producto(9, "Salmón fresco", "Lomo de 300 g", "Pescado", 6.95, 6, imagen("salmon")));
        lista.add(new Producto(10, "Aceite de oliva virgen extra", "Botella de 1 L", "Despensa", 8.50, 0, imagen("aceite")));
        return lista;
    }

    // Imagen de ejemplo distinta para cada producto (si no carga, Glide muestra el icono de error)
    private static String imagen(String clave) {
        return "https://picsum.photos/seed/" + clave + "/200";
    }
}
