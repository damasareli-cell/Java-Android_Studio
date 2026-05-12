package com.example.bukanaapp.model;

import java.util.List;

public class ReservaSolicitud {
    private String cliente_dni;
    private String fecha_reserva;
    private String hora_reserva;
    private int cantidad_personas;
    private List<DetalleReservaSolicitud> detalles;

    public ReservaSolicitud(String cliente_dni, String fecha_reserva, String hora_reserva, int cantidad_personas, List<DetalleReservaSolicitud> detalles) {
        this.cliente_dni = cliente_dni;
        this.fecha_reserva = fecha_reserva;
        this.hora_reserva = hora_reserva;
        this.cantidad_personas = cantidad_personas;
        this.detalles = detalles;
    }

    public String getCliente_dni() { return cliente_dni; }
    public String getFecha_reserva() { return fecha_reserva; }
    public String getHora_reserva() { return hora_reserva; }
    public int getCantidad_personas() { return cantidad_personas; }
    public List<DetalleReservaSolicitud> getDetalles() { return detalles; }
}
