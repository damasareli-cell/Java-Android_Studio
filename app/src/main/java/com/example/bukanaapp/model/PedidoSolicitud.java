package com.example.bukanaapp.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class PedidoSolicitud {
    private String cliente_dni;
    private double total;
    
    @SerializedName("direccion_entrega")
    private String direccionEntrega;
    
    @SerializedName("metodo_pago")
    private String metodoPago;

    // Campos para la tarjeta
    private String numero_tarjeta;
    private String fecha_vencimiento;
    private String cvv;
    
    private List<DetallePedidoSolicitud> detalles;

    public PedidoSolicitud(String cliente_dni, double total, String direccionEntrega, String metodoPago, List<DetallePedidoSolicitud> detalles) {
        this.cliente_dni = cliente_dni;
        this.total = total;
        this.direccionEntrega = direccionEntrega;
        this.metodoPago = metodoPago;
        this.detalles = detalles;
    }

    // Getters y Setters para los nuevos campos
    public void setTarjeta(String numero, String fecha, String cvv) {
        this.numero_tarjeta = numero;
        this.fecha_vencimiento = fecha;
        this.cvv = cvv;
    }

    public String getCliente_dni() { return cliente_dni; }
    public double getTotal() { return total; }
    public String getDireccionEntrega() { return direccionEntrega; }
    public String getMetodoPago() { return metodoPago; }
    public List<DetallePedidoSolicitud> getDetalles() { return detalles; }
}
