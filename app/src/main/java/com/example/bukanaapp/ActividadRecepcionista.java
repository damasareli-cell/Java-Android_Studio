package com.example.bukanaapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

public class ActividadRecepcionista extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_recepcionista);
        
        TextView tvNombre = findViewById(R.id.tv_nombre_recepcionista);
        MaterialCardView btnGestionarCategorias = findViewById(R.id.btn_gestionar_categorias);
        MaterialCardView btnGestionarProductos = findViewById(R.id.btn_gestionar_productos);
        MaterialCardView btnGestionarPedidos = findViewById(R.id.btn_gestionar_pedidos);
        MaterialCardView btnGestionarComplementos = findViewById(R.id.btn_gestionar_complementos);
        Button btnCerrarSesion = findViewById(R.id.btn_cerrar_sesion_recepcionista);

        String nombre = getIntent().getStringExtra("nombre");
        if (nombre != null) {
            tvNombre.setText("Bienvenido: " + nombre);
        }

        btnGestionarCategorias.setOnClickListener(v -> {
            Intent intent = new Intent(this, ActividadGestionCategorias.class);
            startActivity(intent);
        });

        btnGestionarProductos.setOnClickListener(v -> {
            Intent intent = new Intent(this, ActividadGestionProductos.class);
            startActivity(intent);
        });

        btnGestionarPedidos.setOnClickListener(v -> {
            Intent intent = new Intent(this, ActividadAsignacionPedidos.class);
            startActivity(intent);
        });

        btnGestionarComplementos.setOnClickListener(v -> {
            Intent intent = new Intent(this, ActividadGestionComplementos.class);
            startActivity(intent);
        });

        btnCerrarSesion.setOnClickListener(v -> cerrarSesion());
    }

    private void cerrarSesion() {
        Intent intent = new Intent(this, ActividadLogin.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
