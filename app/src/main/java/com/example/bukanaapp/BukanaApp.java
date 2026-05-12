package com.example.bukanaapp;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatDelegate;

public class BukanaApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        
        // Aplicar el tema guardado al iniciar la aplicación
        SharedPreferences prefs = getSharedPreferences("AjustesBukana", Context.MODE_PRIVATE);
        boolean modoOscuro = prefs.getBoolean("modo_oscuro", false);
        
        if (modoOscuro) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }

}
