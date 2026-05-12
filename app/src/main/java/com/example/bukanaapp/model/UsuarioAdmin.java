package com.example.bukanaapp.model;

import com.google.gson.annotations.SerializedName;

public class UsuarioAdmin {
    private String dni;
    @SerializedName("P_nombre")
    private String nombre;
    @SerializedName("P_apellido")
    private String apellido;
    private String rol;
    private String correo;
    private String estado;

    public String getDni() { return dni; }
    public String getNombreCompleto() { return nombre + " " + apellido; }
    public String getRol() { return rol; }
    public String getCorreo() { return correo; }
    public String getEstado() { return estado; }
}
