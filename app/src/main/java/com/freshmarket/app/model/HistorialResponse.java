package com.freshmarket.app.model;

import java.util.List;

public class HistorialResponse {
    private String estado;
    private List<Pedido> pedidos;

    public String getEstado() { return estado; }
    public List<Pedido> getPedidos() { return pedidos; }
}