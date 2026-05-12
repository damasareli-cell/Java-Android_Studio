package com.example.bukanaapp.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class CarritoItem implements Serializable {
    private Producto producto;
    private int cantidad;
    private String notas;
    private List<Complemento> complementos;

    public CarritoItem(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.complementos = new ArrayList<>();
        this.notas = "";
    }

    public CarritoItem(Producto producto, int cantidad, List<Complemento> complementos) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.complementos = complementos != null ? complementos : new ArrayList<>();
        this.notas = "";
    }

    public CarritoItem(Producto producto, int cantidad, List<Complemento> complementos, String notas) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.complementos = complementos != null ? complementos : new ArrayList<>();
        this.notas = notas;
    }

    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public List<Complemento> getComplementos() { return complementos; }
    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
    
    public double getSubtotal() {
        double subtotalExtras = 0;
        if (complementos != null) {
            for (Complemento c : complementos) {
                if (c != null) subtotalExtras += c.getPrecio();
            }
        }
        return (producto.getPrecio() + subtotalExtras) * cantidad;
    }
}
