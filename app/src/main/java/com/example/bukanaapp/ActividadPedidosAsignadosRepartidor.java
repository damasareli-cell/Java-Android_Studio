package com.example.bukanaapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bukanaapp.adapter.PedidoAsignadoAdapter;
import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.Pedido;
import com.example.bukanaapp.model.RegistroClienteRespuesta;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActividadPedidosAsignadosRepartidor extends AppCompatActivity implements PedidoAsignadoAdapter.OnPedidoAsignadoClickListener {

    private RecyclerView rvPedidos;
    private PedidoAsignadoAdapter adapter;
    private List<Pedido> listaPedidos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_pedidos_asignados_repartidor);

        rvPedidos = findViewById(R.id.rv_pedidos_asignados);
        rvPedidos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PedidoAsignadoAdapter(listaPedidos, this);
        rvPedidos.setAdapter(adapter);

        obtenerPedidosAsignados();
    }

    private void obtenerPedidosAsignados() {
        SharedPreferences prefs = getSharedPreferences("SesionBukana", Context.MODE_PRIVATE);
        String dni = prefs.getString("dni", null);

        if (dni != null) {
            RetrofitClient.getApiService().getPedidosAsignados(dni).enqueue(new Callback<List<Pedido>>() {
                @Override
                public void onResponse(Call<List<Pedido>> call, Response<List<Pedido>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        listaPedidos = response.body();
                        adapter.setPedidos(listaPedidos);
                    }
                }

                @Override
                public void onFailure(Call<List<Pedido>> call, Throwable t) {
                    Toast.makeText(ActividadPedidosAsignadosRepartidor.this, "Error al cargar pedidos", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    public void onEntregadoClick(Pedido pedido) {
        RetrofitClient.getApiService().marcarComoEntregado(pedido.getId()).enqueue(new Callback<RegistroClienteRespuesta>() {
            @Override
            public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ActividadPedidosAsignadosRepartidor.this, "¡Pedido entregado!", Toast.LENGTH_SHORT).show();
                    obtenerPedidosAsignados(); // Recargar lista
                }
            }

            @Override
            public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {
                Toast.makeText(ActividadPedidosAsignadosRepartidor.this, "Error de red", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
