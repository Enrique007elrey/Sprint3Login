package com.freshmarket.app.model;

import com.google.gson.annotations.SerializedName;

public class PedidoResponse {
    private String estado;

    @SerializedName("pedido_id")
    private int pedidoId;

    private String mensaje;

    public String getEstado() { return estado; }
    public int getPedidoId() { return pedidoId; }
    public String getMensaje() { return mensaje; }
}