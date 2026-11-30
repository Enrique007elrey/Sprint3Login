package com.freshmarket.app.model;

import com.google.gson.annotations.SerializedName;

public class LineaPedido {

    @SerializedName("producto_id")
    private int productoId;

    private int cantidad;

    @SerializedName("precio_unitario")
    private double precioUnitario;

    // Solo lo envía el servidor en el historial, para mostrar el detalle
    private String nombre;

    public LineaPedido(int productoId, int cantidad, double precioUnitario) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public int getProductoId() { return productoId; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public String getNombre() { return nombre; }
}