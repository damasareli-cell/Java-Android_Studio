package com.example.bukanaapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.RegistroClienteRespuesta;
import com.example.bukanaapp.model.RegistroPersonalSolicitud;
import com.google.android.material.card.MaterialCardView;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActividadRegistroPersonal extends AppCompatActivity {

    private EditText etDni, etPNombre, etSNombre, etPApellido, etSApellido, etEdad, etCorreo, etTelefono, etContrasena;
    private EditText etPais, etCiudad, etDireccion;
    private EditText etPlaca, etTipoVehiculo, etExperiencia;
    private AutoCompleteTextView spGenero;
    private MaterialCardView layoutRepartidor;
    private TextView tvTitulo;
    private Button btnGuardar;
    private String rolARegistrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_registro_personal);

        rolARegistrar = getIntent().getStringExtra("rol_a_registrar");

        tvTitulo = findViewById(R.id.tv_titulo_registro);
        etDni = findViewById(R.id.et_dni_p);
        etPNombre = findViewById(R.id.et_p_nombre_p);
        etSNombre = findViewById(R.id.et_s_nombre_p);
        etPApellido = findViewById(R.id.et_p_apellido_p);
        etSApellido = findViewById(R.id.et_s_apellido_p);
        etEdad = findViewById(R.id.et_edad_p);
        spGenero = findViewById(R.id.sp_genero_p);
        
        etPais = findViewById(R.id.et_pais_p);
        etCiudad = findViewById(R.id.et_ciudad_p);
        etDireccion = findViewById(R.id.et_direccion_p);
        
        etCorreo = findViewById(R.id.et_correo_p);
        etTelefono = findViewById(R.id.et_telefono_p);
        etContrasena = findViewById(R.id.et_contrasena_p);
        
        layoutRepartidor = findViewById(R.id.layout_repartidor_extra);
        etPlaca = findViewById(R.id.et_placa);
        etTipoVehiculo = findViewById(R.id.et_tipo_vehiculo);
        etExperiencia = findViewById(R.id.et_experiencia);
        
        btnGuardar = findViewById(R.id.btn_guardar_personal);

        if (rolARegistrar != null) {
            tvTitulo.setText("Nuevo\n" + rolARegistrar.substring(0, 1).toUpperCase() + rolARegistrar.substring(1));
            if ("repartidor".equals(rolARegistrar)) {
                layoutRepartidor.setVisibility(View.VISIBLE);
            }
        }

        String[] opcionesGenero = {"Masculino", "Femenino", "Otro"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, opcionesGenero);
        spGenero.setAdapter(adapter);

        btnGuardar.setOnClickListener(v -> guardarPersonal());
    }

    private void guardarPersonal() {
        String dni = etDni.getText().toString().trim();
        String p_nombre = etPNombre.getText().toString().trim();
        String s_nombre = etSNombre.getText().toString().trim();
        String p_apellido = etPApellido.getText().toString().trim();
        String s_apellido = etSApellido.getText().toString().trim();
        String edadStr = etEdad.getText().toString().trim();
        String genero = spGenero.getText().toString();
        String pais = etPais.getText().toString().trim();
        String ciudad = etCiudad.getText().toString().trim();
        String direccion = etDireccion.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();
        String contrasena = etContrasena.getText().toString().trim();

        if (dni.isEmpty() || p_nombre.isEmpty() || p_apellido.isEmpty() || correo.isEmpty() || contrasena.isEmpty()) {
            Toast.makeText(this, "Campos obligatorios vacíos", Toast.LENGTH_SHORT).show();
            return;
        }

        RegistroPersonalSolicitud solicitud = new RegistroPersonalSolicitud(
                dni, p_nombre, s_nombre, p_apellido, s_apellido, 
                Integer.parseInt(edadStr), genero, correo, telefono, contrasena, rolARegistrar,
                pais, ciudad, direccion
        );

        if ("repartidor".equals(rolARegistrar)) {
            solicitud.setDatosVehiculo(etPlaca.getText().toString(), etTipoVehiculo.getText().toString(), etExperiencia.getText().toString());
        }

        RetrofitClient.getApiService().registrarPersonal(solicitud).enqueue(new Callback<RegistroClienteRespuesta>() {
            @Override
            public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ActividadRegistroPersonal.this, "¡Registro Exitoso!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(ActividadRegistroPersonal.this, "Error al registrar", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {
                Toast.makeText(ActividadRegistroPersonal.this, "Falla de red", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
