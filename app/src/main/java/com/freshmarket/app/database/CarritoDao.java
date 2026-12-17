package com.freshmarket.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.freshmarket.app.model.ItemCarrito;
import com.freshmarket.app.model.Producto;

import java.util.ArrayList;
import java.util.List;

import static com.freshmarket.app.database.FreshMarketDbHelper.*;

/**
 * Operaciones del carrito sobre la tabla carrito_local.
 * Todas las consultas usan parámetros (?) o ContentValues, nunca concatenan valores.
 */
public class CarritoDao {

    private final FreshMarketDbHelper dbHelper;

    public CarritoDao(Context context) {
        dbHelper = FreshMarketDbHelper.getInstance(context);
    }

    /**
     * Añade un producto al carrito. Si ya estaba, suma la cantidad nueva a la que tenía.
     */
    public void anadirProducto(Producto producto, int cantidad) {
        if (producto == null || cantidad <= 0) return;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String[] args = {String.valueOf(producto.getId())};

        // ¿Ya está el producto en el carrito?
        int cantidadActual = -1;
        try (Cursor c = db.query(TABLA_CARRITO, new String[]{COL_CANTIDAD},
                COL_PRODUCTO_ID + " = ?", args, null, null, null)) {
            if (c.moveToFirst()) {
                cantidadActual = c.getInt(0);
            }
        }

        if (cantidadActual >= 0) {
            // Ya existe: UPDATE sumando la cantidad
            ContentValues valores = new ContentValues();
            valores.put(COL_CANTIDAD, cantidadActual + cantidad);
            db.update(TABLA_CARRITO, valores, COL_PRODUCTO_ID + " = ?", args);
        } else {
            // No existe: INSERT
            ContentValues valores = new ContentValues();
            valores.put(COL_PRODUCTO_ID, producto.getId());
            valores.put(COL_NOMBRE, producto.getNombre());
            valores.put(COL_PRECIO, producto.getPrecio());
            valores.put(COL_CANTIDAD, cantidad);
            valores.put(COL_IMAGEN_URL, producto.getImagenUrl());
            db.insert(TABLA_CARRITO, null, valores);
        }
    }

    /** Devuelve todas las líneas del carrito (en el orden en que se añadieron). */
    public List<ItemCarrito> obtenerCarrito() {
        List<ItemCarrito> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(TABLA_CARRITO, null, null, null, null, null,
                COL_ID_LOCAL + " ASC")) {
            while (c.moveToNext()) {
                lista.add(new ItemCarrito(
                        c.getInt(c.getColumnIndexOrThrow(COL_ID_LOCAL)),
                        c.getInt(c.getColumnIndexOrThrow(COL_PRODUCTO_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_NOMBRE)),
                        c.getDouble(c.getColumnIndexOrThrow(COL_PRECIO)),
                        c.getInt(c.getColumnIndexOrThrow(COL_CANTIDAD)),
                        c.getString(c.getColumnIndexOrThrow(COL_IMAGEN_URL))));
            }
        }
        return lista;
    }

    /** Cambia la cantidad de un producto del carrito. */
    public void actualizarCantidad(int productoId, int cantidad) {
        ContentValues valores = new ContentValues();
        valores.put(COL_CANTIDAD, cantidad);
        dbHelper.getWritableDatabase().update(TABLA_CARRITO, valores,
                COL_PRODUCTO_ID + " = ?", new String[]{String.valueOf(productoId)});
    }

    /** Quita un producto del carrito. */
    public void eliminarProducto(int productoId) {
        dbHelper.getWritableDatabase().delete(TABLA_CARRITO,
                COL_PRODUCTO_ID + " = ?", new String[]{String.valueOf(productoId)});
    }

    /** Borra todas las líneas del carrito (por ejemplo, después de confirmar el pedido). */
    public void vaciarCarrito() {
        dbHelper.getWritableDatabase().delete(TABLA_CARRITO, null, null);
    }

    /** Suma de todas las cantidades del carrito (se muestra en el badge del menú). */
    public int contarUnidades() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT SUM(" + COL_CANTIDAD + ") FROM " + TABLA_CARRITO, null)) {
            if (c.moveToFirst()) {
                return c.getInt(0); // si la tabla está vacía SUM es NULL y getInt devuelve 0
            }
        }
        return 0;
    }
}
