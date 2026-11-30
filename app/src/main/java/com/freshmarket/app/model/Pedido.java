package com.freshmarket.app.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Pedido {

    private Integer id;  // null al enviarlo; lo rellena el servidor

    @SerializedName("cliente_nombre")
    private String clienteNombre;

    private String direccion;
    private double total;

    @SerializedName("fecha_pedido")
    private String fechaPedido;

    private List<LineaPedido> lineas;

    // Constructor para crear un pedido nuevo desde el carrito
    public Pedido(String clienteNombre, String direccion, double total, List<LineaPedido> lineas) {
        this.clienteNombre = clienteNombre;
        this.direccion = direccion;
        this.total = total;
        this.lineas = lineas;
    }

    public int getNumArticulos() {
        int n = 0;
        if (lineas != null) {
            for (LineaPedido l : lineas) n += l.getCantidad();
        }
        return n;
    }

    public Integer getId() { return id; }
    public String getClienteNombre() { return clienteNombre; }
    public String getDireccion() { return direccion; }
    public double getTotal() { return total; }
    public String getFechaPedido() { return fechaPedido; }
    public List<LineaPedido> getLineas() { return lineas; }
}