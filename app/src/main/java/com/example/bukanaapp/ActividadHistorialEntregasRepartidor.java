package com.example.bukanaapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bukanaapp.adapter.HistorialEntregaAdapter;
import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.Pedido;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActividadHistorialEntregasRepartidor extends AppCompatActivity {

    private RecyclerView rvHistorial;
    private HistorialEntregaAdapter adapter;
    private List<Pedido> listaHistorial = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_historial_entregas_repartidor);

        rvHistorial = findViewById(R.id.rv_historial_entregas);
        rvHistorial.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistorialEntregaAdapter(listaHistorial);
        rvHistorial.setAdapter(adapter);

        obtenerHistorial();
    }

    private void obtenerHistorial() {
        SharedPreferences prefs = getSharedPreferences("SesionBukana", Context.MODE_PRIVATE);
        String dni = prefs.getString("dni", null);

        if (dni != null) {
            RetrofitClient.getApiService().getHistorialEntregas(dni).enqueue(new Callback<List<Pedido>>() {
                @Override
                public void onResponse(Call<List<Pedido>> call, Response<List<Pedido>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        listaHistorial = response.body();
                        adapter.setPedidos(listaHistorial);
                    }
                }

                @Override
                public void onFailure(Call<List<Pedido>> call, Throwable t) {
                    Toast.makeText(ActividadHistorialEntregasRepartidor.this, "Error al cargar historial", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
