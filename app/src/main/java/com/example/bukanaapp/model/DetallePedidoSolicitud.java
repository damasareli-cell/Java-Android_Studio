package com.example.bukanaapp.model;

import java.util.List;

public class DetallePedidoSolicitud {
    private int producto_id;
    private int cantidad;
    private double precio_unitario;
    private double subtotal;
    private String notas;
    private List<Complemento> complementos;

    public DetallePedidoSolicitud(int producto_id, int cantidad, double precio_unitario, double subtotal, List<Complemento> complementos, String notas) {
        this.producto_id = producto_id;
        this.cantidad = cantidad;
        this.precio_unitario = precio_unitario;
        this.subtotal = subtotal;
        this.complementos = complementos;
        this.notas = notas;
    }

    public int getProducto_id() { return producto_id; }
    public int getCantidad() { return cantidad; }
    public double getPrecio_unitario() { return precio_unitario; }
    public double getSubtotal() { return subtotal; }
    public List<Complemento> getComplementos() { return complementos; }
    public String getNotas() { return notas; }
}
