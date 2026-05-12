package com.example.bukanaapp.model;

import java.io.Serializable;

public class Complemento implements Serializable {
    private int id;
    private String nombre;
    private double precio;
    private String imagen;
    private String estado;
    private boolean seleccionado; // Para saber si el cliente lo marcó

    public Complemento(int id, String nombre, double precio, String imagen) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.imagen = imagen;
        this.seleccionado = false;
    }

    // Getters y Setters
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public String getImagen() { return imagen; }
    public boolean isSeleccionado() { return seleccionado; }
    public void setSeleccionado(boolean seleccionado) { this.seleccionado = seleccionado; }
}
