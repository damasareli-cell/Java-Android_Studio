package com.example.bukanaapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bukanaapp.adapter.PedidoPendienteAdapter;
import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.Pedido;
import com.example.bukanaapp.model.RegistroClienteRespuesta;
import com.example.bukanaapp.model.Repartidor;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActividadAsignacionPedidos extends AppCompatActivity implements PedidoPendienteAdapter.OnAsignarClickListener {

    private RecyclerView rvPedidos;
    private PedidoPendienteAdapter adapter;
    private List<Pedido> listaPedidos = new ArrayList<>();
    private List<Repartidor> listaRepartidores = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_asignacion_pedidos);

        rvPedidos = findViewById(R.id.rv_pedidos_pendientes);
        rvPedidos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PedidoPendienteAdapter(listaPedidos, this);
        rvPedidos.setAdapter(adapter);

        obtenerPedidosPendientes();
        obtenerRepartidoresDisponibles();
    }

    private void obtenerPedidosPendientes() {
        RetrofitClient.getApiService().getPedidosPendientes().enqueue(new Callback<List<Pedido>>() {
            @Override
            public void onResponse(Call<List<Pedido>> call, Response<List<Pedido>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaPedidos = response.body();
                    adapter.setPedidos(listaPedidos);
                }
            }
            @Override
            public void onFailure(Call<List<Pedido>> call, Throwable t) {
                Toast.makeText(ActividadAsignacionPedidos.this, "Error al cargar pedidos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void obtenerRepartidoresDisponibles() {
        RetrofitClient.getApiService().getRepartidoresDisponibles().enqueue(new Callback<List<Repartidor>>() {
            @Override
            public void onResponse(Call<List<Repartidor>> call, Response<List<Repartidor>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaRepartidores = response.body();
                }
            }
            @Override
            public void onFailure(Call<List<Repartidor>> call, Throwable t) {}
        });
    }

    @Override
    public void onAsignarClick(Pedido pedido) {
        if (listaRepartidores.isEmpty()) {
            Toast.makeText(this, "No hay repartidores disponibles", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Asignar Repartidor");

        View view = LayoutInflater.from(this).inflate(R.layout.dialogo_asignar_repartidor, null);
        Spinner spRepartidores = view.findViewById(R.id.sp_repartidores_disponibles);

        List<String> nombres = new ArrayList<>();
        for (Repartidor r : listaRepartidores) {
            nombres.add(r.getNombre_completo() + " (" + r.getTipo_vehiculo() + ")");
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, nombres);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRepartidores.setAdapter(spinnerAdapter);

        builder.setView(view);
        builder.setPositiveButton("Asignar", (dialog, which) -> {
            int pos = spRepartidores.getSelectedItemPosition();
            int repartidorId = listaRepartidores.get(pos).getId();
            procesarAsignacion(pedido.getId(), repartidorId);
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    @Override
    public void onStatusClick(Pedido pedido) {
        String[] estados = {"pendiente", "preparando", "listo para entrega", "cancelado"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Seleccionar Estado para Pedido #" + pedido.getId());
        builder.setItems(estados, (dialog, which) -> {
            actualizarEstadoManual(pedido.getId(), estados[which]);
        });
        builder.show();
    }

    private void actualizarEstadoManual(int pedidoId, String nuevoEstado) {
        RetrofitClient.getApiService().actualizarEstadoPedido(pedidoId, nuevoEstado).enqueue(new Callback<RegistroClienteRespuesta>() {
            @Override
            public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ActividadAsignacionPedidos.this, "Estado actualizado con éxito", Toast.LENGTH_SHORT).show();
                    obtenerPedidosPendientes();
                }
            }
            @Override
            public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {
                Toast.makeText(ActividadAsignacionPedidos.this, "Error al actualizar", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void procesarAsignacion(int pedidoId, int repartidorId) {
        RetrofitClient.getApiService().asignarPedido(pedidoId, repartidorId).enqueue(new Callback<RegistroClienteRespuesta>() {
            @Override
            public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String msg = response.body().getNotificacionCliente();
                    Toast.makeText(ActividadAsignacionPedidos.this, 
                        msg != null ? msg : "Pedido asignado correctamente", 
                        Toast.LENGTH_LONG).show();
                    obtenerPedidosPendientes(); // Recargar lista
                }
            }
            @Override
            public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {
                Toast.makeText(ActividadAsignacionPedidos.this, "Error de red", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
