package com.freshmarket.app.network;

import com.freshmarket.app.model.HistorialResponse;
import com.freshmarket.app.model.Pedido;
import com.freshmarket.app.model.PedidoResponse;
import com.freshmarket.app.model.ProductosResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

/**
 * Endpoints de la API PHP. Si un @Query vale null, Retrofit no lo añade a la URL,
 * así que getProductos(null, null) trae todos los productos.
 */
public interface ApiService {

    @GET("productos.php")
    Call<ProductosResponse> getProductos(@Query("categoria") String categoria,
                                         @Query("q") String busqueda);

    @POST("crear_pedido.php")
    Call<PedidoResponse> crearPedido(@Body Pedido pedido);

    @GET("historial_pedidos.php")
    Call<HistorialResponse> getHistorial(@Query("cliente") String cliente);
}
