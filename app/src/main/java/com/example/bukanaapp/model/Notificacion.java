package com.example.bukanaapp.model;

import com.google.gson.annotations.SerializedName;

public class Notificacion {
    private int id;
    @SerializedName("cliente_dni")
    private String clienteDni;
    private String titulo;
    private String mensaje;
    private int leido;
    private String fecha;

    public int getId() { return id; }
    public String getClienteDni() { return clienteDni; }
    public String getTitulo() { return titulo; }
    public String getMensaje() { return mensaje; }
    public int getLeido() { return leido; }
    public String getFecha() { return fecha; }
}
