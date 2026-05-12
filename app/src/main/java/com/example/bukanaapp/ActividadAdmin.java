package com.example.bukanaapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.button.MaterialButton;

public class ActividadAdmin extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_admin);
        
        TextView tvNombre = findViewById(R.id.tv_nombre_admin);
        MaterialCardView cardRecepcionista = findViewById(R.id.card_reg_recepcionista);
        MaterialCardView cardRepartidor = findViewById(R.id.card_reg_repartidor);
        
        MaterialButton btnVerClientes = findViewById(R.id.btn_ver_clientes);
        MaterialButton btnVerRecepcionistas = findViewById(R.id.btn_ver_recepcionistas);
        MaterialButton btnVerRepartidores = findViewById(R.id.btn_ver_repartidores);
        MaterialButton btnGestionarAcceso = findViewById(R.id.btn_gestionar_acceso);
        MaterialButton btnReporteVentas = findViewById(R.id.btn_reportes_ventas);
        MaterialButton btnCerrarSesion = findViewById(R.id.btn_cerrar_sesion_admin);


        String nombre = getIntent().getStringExtra("nombre");
        if (nombre != null) tvNombre.setText("Hola, " + nombre);

        // REGISTROS
        cardRecepcionista.setOnClickListener(v -> abrirRegistro("recepcionista"));
        cardRepartidor.setOnClickListener(v -> abrirRegistro("repartidor"));

        // LISTAS CON FILTROS
        btnVerClientes.setOnClickListener(v -> abrirLista("cliente", "LISTA DE CLIENTES"));
        btnVerRecepcionistas.setOnClickListener(v -> abrirLista("recepcionista", "LISTA DE RECEPCIONISTAS"));
        btnVerRepartidores.setOnClickListener(v -> abrirLista("repartidor", "LISTA DE REPARTIDORES"));

        btnGestionarAcceso.setOnClickListener(v -> {
            Intent intent = new Intent(this, ActividadGestionAcceso.class);
            startActivity(intent);
        });

        btnReporteVentas.setOnClickListener(v -> {
            Intent intent = new Intent(this, ActividadReportesAdmin.class);
            startActivity(intent);
        });

        btnCerrarSesion.setOnClickListener(v -> finish());

        verificarStockBajo();
    }

    private void verificarStockBajo() {
        MaterialCardView cardStock = findViewById(R.id.card_alerta_stock);
        TextView tvStock = findViewById(R.id.tv_mensaje_stock);

        com.example.bukanaapp.api.RetrofitClient.getApiService().getStockBajo().enqueue(new retrofit2.Callback<java.util.List<com.example.bukanaapp.model.Producto>>() {
            @Override
            public void onResponse(retrofit2.Call<java.util.List<com.example.bukanaapp.model.Producto>> call, retrofit2.Response<java.util.List<com.example.bukanaapp.model.Producto>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    int count = response.body().size();
                    cardStock.setVisibility(android.view.View.VISIBLE);
                    tvStock.setText("¡Alerta! " + count + " productos tienen poco stock (<= 5).");

                    cardStock.setOnClickListener(v -> {
                        Intent intent = new Intent(ActividadAdmin.this, ActividadGestionProductos.class);
                        startActivity(intent);
                    });
                }
            }

            @Override
            public void onFailure(retrofit2.Call<java.util.List<com.example.bukanaapp.model.Producto>> call, Throwable t) {
            }
        });
    }

    private void abrirRegistro(String rol) {
        Intent intent = new Intent(this, ActividadRegistroPersonal.class);
        intent.putExtra("rol_a_registrar", rol);
        startActivity(intent);
    }

    private void abrirLista(String rol, String titulo) {
        Intent intent = new Intent(this, ActividadListaUsuariosAdmin.class);
        intent.putExtra("rol_filtro", rol);
        intent.putExtra("titulo_lista", titulo);
        startActivity(intent);
    }
}