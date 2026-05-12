package com.example.bukanaapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

public class ActividadRepartidor extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_repartidor);
        
        TextView tvNombre = findViewById(R.id.tv_nombre_repartidor);
        MaterialCardView cardPedidosAsignados = findViewById(R.id.card_pedidos_asignados);
        MaterialCardView cardHistorialEntregas = findViewById(R.id.card_historial_entregas);
        Button btnCerrarSesion = findViewById(R.id.btn_cerrar_sesion_repartidor);

        String nombre = getIntent().getStringExtra("nombre");
        if (nombre != null) {
            tvNombre.setText(nombre);
        }

        cardPedidosAsignados.setOnClickListener(v -> {
            Intent intent = new Intent(this, ActividadPedidosAsignadosRepartidor.class);
            startActivity(intent);
        });

        cardHistorialEntregas.setOnClickListener(v -> {
            Intent intent = new Intent(this, ActividadHistorialEntregasRepartidor.class);
            startActivity(intent);
        });
        
        btnCerrarSesion.setOnClickListener(v -> cerrarSesion());
    }

    private void cerrarSesion() {
        SharedPreferences prefs = getSharedPreferences("SesionBukana", Context.MODE_PRIVATE);
        prefs.edit().clear().apply();

        Intent intent = new Intent(this, ActividadLogin.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
