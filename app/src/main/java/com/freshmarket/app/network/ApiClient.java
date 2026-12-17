package com.freshmarket.app.network;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Crea (una sola vez) el cliente Retrofit que habla con la API PHP de XAMPP.
 */
public final class ApiClient {

    // Emulador -> 10.0.2.2 (es el "localhost" del PC)
    // Móvil físico por Wi-Fi -> IP del PC en la red, por ejemplo "http://192.168.1.X/freshmarket_api/"
    public static final String BASE_URL = "http://10.0.2.2/freshmarket_api/";

    private static ApiService service;

    private ApiClient() { } // no se crean objetos de esta clase

    public static synchronized ApiService getService() {
        if (service == null) {
            // Tiempos de espera cortos: si XAMPP está apagado, avisamos rápido en vez de esperar mucho
            OkHttpClient http = new OkHttpClient.Builder()
                    .connectTimeout(8, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(http)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            service = retrofit.create(ApiService.class);
        }
        return service;
    }
}
