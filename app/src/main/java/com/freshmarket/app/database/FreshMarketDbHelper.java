package com.freshmarket.app.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Crea y abre la base de datos local SQLite de la app (carrito y favoritos).
 * Usamos un singleton para tener una única instancia en toda la app.
 */
public class FreshMarketDbHelper extends SQLiteOpenHelper {

    private static final String NOMBRE_BD = "freshmarket_local.db";
    private static final int VERSION_BD = 1;

    // Tabla del carrito
    public static final String TABLA_CARRITO = "carrito_local";
    public static final String COL_ID_LOCAL = "id_local";
    public static final String COL_PRODUCTO_ID = "producto_id";
    public static final String COL_NOMBRE = "nombre";
    public static final String COL_PRECIO = "precio";
    public static final String COL_CANTIDAD = "cantidad";
    public static final String COL_IMAGEN_URL = "imagen_url";

    // Tabla de favoritos (reutiliza también las columnas de arriba)
    public static final String TABLA_FAVORITOS = "favoritos_local";
    public static final String COL_CATEGORIA = "categoria";

    private static final String CREAR_CARRITO = "CREATE TABLE " + TABLA_CARRITO + " ("
            + COL_ID_LOCAL + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_PRODUCTO_ID + " INTEGER UNIQUE, "
            + COL_NOMBRE + " TEXT, "
            + COL_PRECIO + " REAL, "
            + COL_CANTIDAD + " INTEGER, "
            + COL_IMAGEN_URL + " TEXT)";

    private static final String CREAR_FAVORITOS = "CREATE TABLE " + TABLA_FAVORITOS + " ("
            + COL_PRODUCTO_ID + " INTEGER PRIMARY KEY, "
            + COL_NOMBRE + " TEXT, "
            + COL_PRECIO + " REAL, "
            + COL_CATEGORIA + " TEXT, "
            + COL_IMAGEN_URL + " TEXT)";

    // Única instancia (singleton)
    private static FreshMarketDbHelper instancia;

    /** Devuelve siempre la misma instancia. Usa el applicationContext para no retener Activities. */
    public static synchronized FreshMarketDbHelper getInstance(Context context) {
        if (instancia == null) {
            instancia = new FreshMarketDbHelper(context.getApplicationContext());
        }
        return instancia;
    }

    // Constructor privado: solo se crea desde getInstance()
    private FreshMarketDbHelper(Context context) {
        super(context, NOMBRE_BD, null, VERSION_BD);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREAR_CARRITO);
        db.execSQL(CREAR_FAVORITOS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Versión sencilla: borramos las tablas y las volvemos a crear
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_CARRITO);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_FAVORITOS);
        onCreate(db);
    }
}
