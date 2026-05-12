package com.example.bukanaapp.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class Factura implements Serializable {
    private int id;
    private String fecha;
    private double subtotal;
    private double impuesto;
    private double total;
    
    @SerializedName("cliente_nombre")
    private String clienteNombre;
    
    private List<DetallePedidoSolicitud> detalles;

    // Getters
    public int getId() { return id; }
    public String getFecha() { return fecha; }
    public double getSubtotal() { return subtotal; }
    public double getImpuesto() { return impuesto; }
    public double getTotal() { return total; }
    public String getClienteNombre() { return clienteNombre; }
    public List<DetallePedidoSolicitud> getDetalles() { return detalles; }
}
