package com.example.bukanaapp;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.ConfiguracionAcceso;
import com.example.bukanaapp.model.RegistroClienteRespuesta;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActividadGestionAcceso extends AppCompatActivity {

    private MaterialSwitch switchAcceso;
    private TextInputEditText etMensaje;
    private MaterialButton btnGuardar, btnAddFecha, btnClear;
    private TextView tvListaVacaciones;
    private List<String> listaVacaciones = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_gestion_acceso);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_acceso);
        switchAcceso = findViewById(R.id.switch_acceso_app);
        etMensaje = findViewById(R.id.et_mensaje_bloqueo);
        btnGuardar = findViewById(R.id.btn_guardar_acceso);
        btnAddFecha = findViewById(R.id.btn_seleccionar_fecha);
        btnClear = findViewById(R.id.btn_limpiar_vacaciones);
        tvListaVacaciones = findViewById(R.id.tv_lista_vacaciones);

        toolbar.setNavigationOnClickListener(v -> finish());

        // Cargar configuración actual
        cargarConfiguracion();

        btnAddFecha.setOnClickListener(v -> mostrarDatePicker());
        btnClear.setOnClickListener(v -> {
            listaVacaciones.clear();
            actualizarVistaLista();
        });

        btnGuardar.setOnClickListener(v -> {
            String mensaje = etMensaje.getText().toString().trim();
            boolean activa = switchAcceso.isChecked();

            if (!activa && mensaje.isEmpty()) {
                etMensaje.setError("Ingresa el motivo del cierre");
                return;
            }

            guardarConfiguracion(new ConfiguracionAcceso(activa, mensaje, listaVacaciones));
        });
    }

    private void mostrarDatePicker() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            // Formato YYYY-MM-DD
            String fecha = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
            if (!listaVacaciones.contains(fecha)) {
                listaVacaciones.add(fecha);
                Collections.sort(listaVacaciones);
                actualizarVistaLista();
            }
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void actualizarVistaLista() {
        if (listaVacaciones.isEmpty()) {
            tvListaVacaciones.setText("No hay días seleccionados");
            btnClear.setVisibility(View.GONE);
        } else {
            StringBuilder sb = new StringBuilder("Días seleccionados:\n");
            for (String s : listaVacaciones) {
                sb.append("• ").append(s).append("\n");
            }
            tvListaVacaciones.setText(sb.toString().trim());
            btnClear.setVisibility(View.VISIBLE);
        }
    }

    private void cargarConfiguracion() {
        RetrofitClient.getApiService().obtenerConfiguracionAcceso().enqueue(new Callback<ConfiguracionAcceso>() {
            @Override
            public void onResponse(@NonNull Call<ConfiguracionAcceso> call, @NonNull Response<ConfiguracionAcceso> response) {
                if (response.isSuccessful() && response.body() != null) {
                    switchAcceso.setChecked(response.body().isAppActiva());
                    etMensaje.setText(response.body().getMensajeBloqueo());
                    if (response.body().getDiasVacaciones() != null) {
                        listaVacaciones = response.body().getDiasVacaciones();
                        actualizarVistaLista();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ConfiguracionAcceso> call, @NonNull Throwable t) {
                Toast.makeText(ActividadGestionAcceso.this, "Error de red al cargar", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void guardarConfiguracion(ConfiguracionAcceso config) {
        btnGuardar.setEnabled(false);
        RetrofitClient.getApiService().actualizarAcceso(config).enqueue(new Callback<RegistroClienteRespuesta>() {
            @Override
            public void onResponse(@NonNull Call<RegistroClienteRespuesta> call, @NonNull Response<RegistroClienteRespuesta> response) {
                btnGuardar.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(ActividadGestionAcceso.this, "Acceso actualizado", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(ActividadGestionAcceso.this, "Error " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<RegistroClienteRespuesta> call, @NonNull Throwable t) {
                btnGuardar.setEnabled(true);
                Toast.makeText(ActividadGestionAcceso.this, "Falla de conexión", Toast.LENGTH_SHORT).show();
            }
        });
    }
}