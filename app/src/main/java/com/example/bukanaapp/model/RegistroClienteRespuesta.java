package com.example.bukanaapp.model;

import com.google.gson.annotations.SerializedName;

public class RegistroClienteRespuesta {
    @SerializedName(value = "exito", alternate = {"success"})
    private boolean exito;
    
    @SerializedName(value = "mensaje", alternate = {"message"})
    private String mensaje;
    
    private Factura factura;
    private String paypal_link;
    @SerializedName("notificacion_cliente")
    private String notificacionCliente;

    public boolean isExito() { return exito; }
    public String getMensaje() { return mensaje; }
    public Factura getFactura() { return factura; }
    public String getPaypalLink() { return paypal_link; }
    public String getNotificacionCliente() { return notificacionCliente; }
}
