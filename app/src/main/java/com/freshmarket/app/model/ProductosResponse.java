package com.freshmarket.app.model;

import java.util.List;

public class ProductosResponse {
    private String estado;
    private List<Producto> productos;

    public String getEstado() { return estado; }
    public List<Producto> getProductos() { return productos; }
}