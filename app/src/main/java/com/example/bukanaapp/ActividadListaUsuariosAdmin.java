package com.example.bukanaapp;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bukanaapp.adapter.UsuarioAdminAdapter;
import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.RegistroClienteRespuesta;
import com.example.bukanaapp.model.UsuarioAdmin;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActividadListaUsuariosAdmin extends AppCompatActivity implements UsuarioAdminAdapter.OnUserActionListener {

    private RecyclerView rvUsuarios;
    private UsuarioAdminAdapter adapter;
    private List<UsuarioAdmin> listaUsuarios = new ArrayList<>();
    private String rolFiltro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_lista_usuarios_admin);

        TextView tvTitulo = findViewById(R.id.tv_titulo_lista);
        SearchView svUsuarios = findViewById(R.id.sv_usuarios_lista);
        rvUsuarios = findViewById(R.id.rv_usuarios_lista);

        rolFiltro = getIntent().getStringExtra("rol_filtro");
        String titulo = getIntent().getStringExtra("titulo_lista");

        if (titulo != null) tvTitulo.setText(titulo);

        rvUsuarios.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UsuarioAdminAdapter(listaUsuarios, this);
        rvUsuarios.setAdapter(adapter);

        svUsuarios.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filtrar(newText, rolFiltro);
                return true;
            }
        });

        obtenerUsuarios();
    }

    private void obtenerUsuarios() {
        RetrofitClient.getApiService().obtenerUsuariosPorRol(rolFiltro).enqueue(new Callback<List<UsuarioAdmin>>() {
            @Override
            public void onResponse(Call<List<UsuarioAdmin>> call, Response<List<UsuarioAdmin>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaUsuarios = response.body();
                    adapter.setUsuarios(listaUsuarios);
                } else {
                    Toast.makeText(ActividadListaUsuariosAdmin.this, "No se encontraron usuarios", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<UsuarioAdmin>> call, Throwable t) {
                Toast.makeText(ActividadListaUsuariosAdmin.this, "Error de red", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEdit(UsuarioAdmin user) {
        // Implementar diálogo de edición si es necesario
        Toast.makeText(this, "Editar: " + user.getNombreCompleto(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDelete(String dni) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Usuario")
                .setMessage("¿Estás seguro de eliminar este usuario?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    RetrofitClient.getApiService().eliminarUsuario(dni).enqueue(new Callback<RegistroClienteRespuesta>() {
                        @Override
                        public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                            if (response.isSuccessful()) {
                                obtenerUsuarios();
                                Toast.makeText(ActividadListaUsuariosAdmin.this, "Usuario eliminado", Toast.LENGTH_SHORT).show();
                            }
                        }
                        @Override
                        public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {}
                    });
                })
                .setNegativeButton("No", null)
                .show();
    }
}
