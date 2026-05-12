package com.example.bukanaapp.model;

public class LoginRequest {
    private String correo;
    private String contrasena; // Este es el campo que recibirá Laravel como $request->contrasena

    public LoginRequest(String correo, String contrasena) {
        this.correo = correo;
        this.contrasena = contrasena;
    }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
}
