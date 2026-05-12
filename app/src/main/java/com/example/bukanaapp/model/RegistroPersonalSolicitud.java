package com.example.bukanaapp.model;

public class RegistroPersonalSolicitud {
    private String dni;
    private String p_nombre;
    private String s_nombre;
    private String p_apellido;
    private String s_apellido;
    private int edad;
    private String genero;
    private String correo;
    private String telefono;
    private String contrasena;
    private String rol;

    // Ubicación
    private String pais;
    private String ciudad;
    private String direccion;

    // Campos para repartidor (pueden ser nulos si es recepcionista)
    private String placa;
    private String tipo_vehiculo;
    private String experiencia;

    public RegistroPersonalSolicitud(String dni, String p_nombre, String s_nombre, String p_apellido, String s_apellido, int edad, String genero, String correo, String telefono, String contrasena, String rol, String pais, String ciudad, String direccion) {
        this.dni = dni;
        this.p_nombre = p_nombre;
        this.s_nombre = s_nombre;
        this.p_apellido = p_apellido;
        this.s_apellido = s_apellido;
        this.edad = edad;
        this.genero = genero;
        this.correo = correo;
        this.telefono = telefono;
        this.contrasena = contrasena;
        this.rol = rol;
        this.pais = pais;
        this.ciudad = ciudad;
        this.direccion = direccion;
    }

    public void setDatosVehiculo(String placa, String tipo_vehiculo, String experiencia) {
        this.placa = placa;
        this.tipo_vehiculo = tipo_vehiculo;
        this.experiencia = experiencia;
    }
}
