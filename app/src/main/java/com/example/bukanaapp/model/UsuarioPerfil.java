package com.example.bukanaapp.model;

public class UsuarioPerfil {
    private String dni;
    private String p_nombre;
    private String s_nombre;
    private String p_apellido;
    private String s_apellido;
    private int edad;
    private String genero;
    private String correo;
    private String telefono;
    private String pais;
    private String ciudad;
    private String direccion;
    private int puntos;

    // Getters
    public String getDni() {
        return dni;
    }

    public int getPuntos() {
        return puntos;
    }

    public String getP_nombre() {
        return p_nombre;
    }

    public String getS_nombre() {
        return s_nombre;
    }

    public String getP_apellido() {
        return p_apellido;
    }

    public String getS_apellido() {
        return s_apellido;
    }

    public int getEdad() {
        return edad;
    }

    public String getGenero() {
        return genero;
    }

    public String getCorreo() {
        return correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getPais() {
        return pais;
    }

    public String getCiudad() {
        return ciudad;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getNombreCompleto() {
        return p_nombre + " " + (s_nombre != null ? s_nombre + " " : "") + p_apellido + " "
                + (s_apellido != null ? s_apellido : "");
    }
}
