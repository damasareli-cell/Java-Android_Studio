package com.example.bukanaapp.model;

public class RegistroClienteSolicitud {
    // Datos personales
    private String dni;
    private String p_nombre;
    private String s_nombre;
    private String p_apellido;
    private String s_apellido;
    private int edad;
    private String genero;

    // Datos de contacto
    private String correo;
    private String telefono;

    // Datos de ubicación
    private String pais;
    private String ciudad;
    private String direccion;

    // Credenciales
    private String contrasena;

    public RegistroClienteSolicitud(String dni, String p_nombre, String s_nombre, String p_apellido, String s_apellido, int edad, String genero, String correo, String telefono, String pais, String ciudad, String direccion, String contrasena) {
        this.dni = dni;
        this.p_nombre = p_nombre;
        this.s_nombre = s_nombre;
        this.p_apellido = p_apellido;
        this.s_apellido = s_apellido;
        this.edad = edad;
        this.genero = genero;
        this.correo = correo;
        this.telefono = telefono;
        this.pais = pais;
        this.ciudad = ciudad;
        this.direccion = direccion;
        this.contrasena = contrasena;
    }

    // Getters y Setters
    public String getDni() { return dni; }
    public String getP_nombre() { return p_nombre; }
    public String getS_nombre() { return s_nombre; }
    public String getP_apellido() { return p_apellido; }
    public String getS_apellido() { return s_apellido; }
    public int getEdad() { return edad; }
    public String getGenero() { return genero; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
    public String getPais() { return pais; }
    public String getCiudad() { return ciudad; }
    public String getDireccion() { return direccion; }
    public String getContrasena() { return contrasena; }
}
