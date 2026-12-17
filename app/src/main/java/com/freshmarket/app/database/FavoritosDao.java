package com.freshmarket.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.freshmarket.app.model.Producto;

import java.util.ArrayList;
import java.util.List;

import static com.freshmarket.app.database.FreshMarketDbHelper.*;

/**
 * Operaciones de favoritos sobre la tabla favoritos_local.
 * Guardamos los datos básicos del producto para poder verlos sin conexión.
 */
public class FavoritosDao {

    private final FreshMarketDbHelper dbHelper;

    public FavoritosDao(Context context) {
        dbHelper = FreshMarketDbHelper.getInstance(context);
    }

    /** Marca un producto como favorito (si ya lo era, actualiza sus datos). */
    public void anadir(Producto producto) {
        if (producto == null) return;
        ContentValues valores = new ContentValues();
        valores.put(COL_PRODUCTO_ID, producto.getId());
        valores.put(COL_NOMBRE, producto.getNombre());
        valores.put(COL_PRECIO, producto.getPrecio());
        valores.put(COL_CATEGORIA, producto.getCategoria());
        valores.put(COL_IMAGEN_URL, producto.getImagenUrl());
        dbHelper.getWritableDatabase().insertWithOnConflict(TABLA_FAVORITOS, null, valores,
                SQLiteDatabase.CONFLICT_REPLACE);
    }

    /** Quita un producto de favoritos. */
    public void eliminar(int productoId) {
        dbHelper.getWritableDatabase().delete(TABLA_FAVORITOS,
                COL_PRODUCTO_ID + " = ?", new String[]{String.valueOf(productoId)});
    }

    /** Indica si un producto está guardado como favorito. */
    public boolean esFavorito(int productoId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(TABLA_FAVORITOS, new String[]{COL_PRODUCTO_ID},
                COL_PRODUCTO_ID + " = ?", new String[]{String.valueOf(productoId)},
                null, null, null)) {
            return c.moveToFirst();
        }
    }

    /** Devuelve todos los favoritos ordenados por nombre. */
    public List<Producto> obtenerFavoritos() {
        List<Producto> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(TABLA_FAVORITOS, null, null, null, null, null,
                COL_NOMBRE + " COLLATE NOCASE ASC")) {
            while (c.moveToNext()) {
                // En favoritos no guardamos descripción ni stock: usamos "" y 0
                Producto p = new Producto(
                        c.getInt(c.getColumnIndexOrThrow(COL_PRODUCTO_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_NOMBRE)),
                        "",
                        c.getString(c.getColumnIndexOrThrow(COL_CATEGORIA)),
                        c.getDouble(c.getColumnIndexOrThrow(COL_PRECIO)),
                        0,
                        c.getString(c.getColumnIndexOrThrow(COL_IMAGEN_URL)));
                p.setFavorito(true);
                lista.add(p);
            }
        }
        return lista;
    }
}
