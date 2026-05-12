package com.example.bukanaapp.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class DetalleFactura implements Serializable {
    private int id;
    
    @SerializedName("producto_id")
    private int productoId;
    
    @SerializedName("producto_nombre")
    private String productoNombre;
    
    private int cantidad;
    
    @SerializedName("precio_unitario")
    private double precioUnitario;
    
    private double subtotal;

    // Getters
    public int getId() { return id; }
    public int getProductoId() { return productoId; }
    public String getProductoNombre() { return productoNombre; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public double getSubtotal() { return subtotal; }
}
