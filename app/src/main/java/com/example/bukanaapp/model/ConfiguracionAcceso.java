package com.example.bukanaapp.model;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

public class ConfiguracionAcceso {
    @SerializedName("app_activa")
    private boolean appActiva;

    @SerializedName("mensaje_bloqueo")
    private String mensajeBloqueo;

    @SerializedName("dias_vacaciones")
    private List<String> diasVacaciones;

    public ConfiguracionAcceso(boolean appActiva, String mensajeBloqueo) {
        this.appActiva = appActiva;
        this.mensajeBloqueo = mensajeBloqueo;
        this.diasVacaciones = new ArrayList<>();
    }

    public ConfiguracionAcceso(boolean appActiva, String mensajeBloqueo, List<String> diasVacaciones) {
        this.appActiva = appActiva;
        this.mensajeBloqueo = mensajeBloqueo;
        this.diasVacaciones = diasVacaciones;
    }

    public boolean isAppActiva() {
        return appActiva;
    }

    public void setAppActiva(boolean appActiva) {
        this.appActiva = appActiva;
    }

    public String getMensajeBloqueo() {
        return mensajeBloqueo;
    }

    public void setMensajeBloqueo(String mensajeBloqueo) {
        this.mensajeBloqueo = mensajeBloqueo;
    }

    public List<String> getDiasVacaciones() {
        return diasVacaciones;
    }

    public void setDiasVacaciones(List<String> diasVacaciones) {
        this.diasVacaciones = diasVacaciones;
    }
}