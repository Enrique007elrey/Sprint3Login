package com.freshmarket.app.model;

import com.google.gson.annotations.SerializedName;

public class Producto {

    private int id;
    private String nombre;
    private String descripcion;
    private String categoria;
    private double precio;
    private int stock;

    @SerializedName("imagen_url")
    private String imagenUrl;

    // No viene del servidor: lo usamos en la app para pintar el corazón
    private transient boolean favorito;

    // Constructor vacío (lo puede usar Gson al leer el JSON del servidor)
    public Producto() { }

    // Constructor completo: para crear productos en la app (datos de prueba, favoritos de SQLite)
    public Producto(int id, String nombre, String descripcion, String categoria,
                    double precio, int stock, String imagenUrl) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.precio = precio;
        this.stock = stock;
        this.imagenUrl = imagenUrl;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public String getCategoria() { return categoria; }
    public double getPrecio() { return precio; }
    public int getStock() { return stock; }
    public String getImagenUrl() { return imagenUrl; }

    public boolean isFavorito() { return favorito; }
    public void setFavorito(boolean favorito) { this.favorito = favorito; }
}