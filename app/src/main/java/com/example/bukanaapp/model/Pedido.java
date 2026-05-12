package com.example.bukanaapp.model;

public class Pedido {
    private int id;
    private String fecha;
    private String estado;
    private double total;
    private String cliente_dni;
    private String cliente_nombre; // Traído con JOIN en Laravel
    private String productos_nombres; // Nuevo campo con resumen de productos

    public int getId() { return id; }
    public String getFecha() { return fecha; }
    public String getEstado() { return estado; }
    public double getTotal() { return total; }
    public String getCliente_dni() { return cliente_dni; }
    public String getCliente_nombre() { return cliente_nombre; }
    public String getProductos_nombres() { return productos_nombres; }
}
