package com.example.bukanaapp.model;

public class DetalleReservaSolicitud {
    private int producto_id;
    private int cantidad;
    private double precio_unitario;
    private double subtotal;

    public DetalleReservaSolicitud(int producto_id, int cantidad, double precio_unitario, double subtotal) {
        this.producto_id = producto_id;
        this.cantidad = cantidad;
        this.precio_unitario = precio_unitario;
        this.subtotal = subtotal;
    }

    public int getProducto_id() { return producto_id; }
    public int getCantidad() { return cantidad; }
    public double getPrecio_unitario() { return precio_unitario; }
    public double getSubtotal() { return subtotal; }
}
