package com.example.bukanaapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.bukanaapp.util.CarritoManager;
import com.example.bukanaapp.util.FavoritosManager;
import com.example.bukanaapp.util.NotificationHelper;
import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.Notificacion;
import com.example.bukanaapp.model.RegistroClienteRespuesta;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.content.SharedPreferences;
import android.os.Handler;
import android.widget.Toast;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActividadCliente extends AppCompatActivity {

    private String usuarioDni;
    private Handler handler = new Handler();
    private Runnable runnableNotificaciones;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_cliente);

        CarritoManager.getInstance(this);
        FavoritosManager.getInstance(this);

        SharedPreferences prefs = getSharedPreferences("SesionBukana", MODE_PRIVATE);
        usuarioDni = prefs.getString("dni", null);

        if (usuarioDni != null) {
            iniciarEscuchaNotificaciones();
        }

        BottomNavigationView bnv = findViewById(R.id.bnv_cliente);

        if (savedInstanceState == null) {
            cargarFragmento(new InicioFragment());
        }

        bnv.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_inicio) {
                cargarFragmento(new InicioFragment());
                return true;
            } else if (id == R.id.nav_reserva) {
                Intent intent = new Intent(this, ActividadReserva.class);
                startActivity(intent);
                return false; 
            } else if (id == R.id.nav_carrito) {
                cargarFragmento(new CarritoFragment());
                return true;
            } else if (id == R.id.nav_favoritos) {
                cargarFragmento(new FavoritosFragment());
                return true;
            } else if (id == R.id.nav_perfil) {
                cargarFragmento(new PerfilFragment());
                return true;
            }
            return false;
        });

        findViewById(R.id.btn_ver_notificaciones).setOnClickListener(v -> {
            cargarFragmento(new NotificacionesFragment());
        });
    }

    private void cargarFragmento(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.contenedor_fragmentos, fragment);
        transaction.commit();
    }

    private void iniciarEscuchaNotificaciones() {
        runnableNotificaciones = new Runnable() {
            @Override
            public void run() {
                revisarNotificaciones();
                handler.postDelayed(this, 10000); // Revisar cada 10 segundos
            }
        };
        handler.post(runnableNotificaciones);
    }

    private void revisarNotificaciones() {
        if (usuarioDni == null) return;
        RetrofitClient.getApiService().getNotificaciones(usuarioDni).enqueue(new Callback<List<Notificacion>>() {
            @Override
            public void onResponse(Call<List<Notificacion>> call, Response<List<Notificacion>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (Notificacion n : response.body()) {
                        NotificationHelper.mostrarNotificacion(ActividadCliente.this, n.getTitulo(), n.getMensaje());
                        marcarLeida(n.getId());
                    }
                }
            }
            @Override
            public void onFailure(Call<List<Notificacion>> call, Throwable t) {}
        });
    }

    private void marcarLeida(int id) {
        RetrofitClient.getApiService().marcarNotificacionLeida(id).enqueue(new Callback<RegistroClienteRespuesta>() {
            @Override
            public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {}
            @Override
            public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {}
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null && runnableNotificaciones != null) {
            handler.removeCallbacks(runnableNotificaciones);
        }
    }
}
