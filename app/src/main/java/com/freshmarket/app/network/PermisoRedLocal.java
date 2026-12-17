package com.freshmarket.app.network;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.content.ContextCompat;

/**
 * Desde Android 17 (API 37) las apps necesitan el permiso ACCESS_LOCAL_NETWORK para conectarse
 * a direcciones de la red local. Nuestro servidor XAMPP lo es: 10.0.2.2 en el emulador
 * o 192.168.1.X en un móvil por Wi-Fi. Sin el permiso, las peticiones a la API se quedan
 * esperando hasta que salta el timeout.
 */
public final class PermisoRedLocal {

    // Se escribe como texto para que compile aunque el SDK no tenga la constante
    public static final String PERMISO = "android.permission.ACCESS_LOCAL_NETWORK";

    private static final int API_ANDROID_17 = 37;

    private PermisoRedLocal() { } // no se crean objetos de esta clase

    /** true si hay que pedir el permiso al usuario (Android 17+ y aún no concedido). */
    public static boolean hayQuePedirlo(Context context) {
        return Build.VERSION.SDK_INT >= API_ANDROID_17
                && ContextCompat.checkSelfPermission(context, PERMISO) != PackageManager.PERMISSION_GRANTED;
    }
}
