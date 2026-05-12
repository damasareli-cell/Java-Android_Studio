package com.example.bukanaapp.model;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {
    private boolean success;
    private String mensaje;
    private String rol;
    private String dni;
    private String nombre;
    
    @SerializedName("app_activa")
    private boolean appActiva = true;
    
    @SerializedName("mensaje_bloqueo")
    private String mensajeBloqueo;

    public boolean isSuccess() { return success; }
    public String getMensaje() { return mensaje; }
    public String getRol() { return rol; }
    public String getDni() { return dni; }
    public String getNombre() { return nombre; }
    public boolean isAppActiva() { return appActiva; }
    public String getMensajeBloqueo() { return mensajeBloqueo; }
}