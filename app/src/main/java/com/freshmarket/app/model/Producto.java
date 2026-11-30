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