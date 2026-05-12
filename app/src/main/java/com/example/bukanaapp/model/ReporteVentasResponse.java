package com.example.bukanaapp.model;
import java.util.List;

public class ReporteVentasResponse {
    private double total_ventas;
    private int total_pedidos;
    private List<VentaDetalle> ventas;

    public double getTotal_ventas() { return total_ventas; }
    public int getTotal_pedidos() { return total_pedidos; }
    public List<VentaDetalle> getVentas() { return ventas; }

    public static class VentaDetalle {
        private int id;
        private double monto;
        private String metodo;
        private String fecha;
        private int pedido_id;
        private String cliente;

        public int getId() { return id; }
        public double getMonto() { return monto; }
        public String getMetodo() { return metodo; }
        public String getFecha() { return fecha; }
        public int getPedido_id() { return pedido_id; }
        public String getCliente() { return cliente; }
    }
}
