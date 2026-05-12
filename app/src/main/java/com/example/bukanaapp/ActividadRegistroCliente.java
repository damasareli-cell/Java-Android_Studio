package com.example.bukanaapp;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.RegistroClienteRespuesta;
import com.example.bukanaapp.model.RegistroClienteSolicitud;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActividadRegistroCliente extends AppCompatActivity {

    private EditText etDni, etPNombre, etSNombre, etPApellido, etSApellido, etEdad, etCorreo, etTelefono, etPais, etCiudad, etDireccion, etContrasena;
    private AutoCompleteTextView spGenero;
    private CheckBox cbTerminos;
    private Button btnRegistrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_registro_cliente);

        etDni = findViewById(R.id.et_dni);
        etPNombre = findViewById(R.id.et_p_nombre);
        etSNombre = findViewById(R.id.et_s_nombre);
        etPApellido = findViewById(R.id.et_p_apellido);
        etSApellido = findViewById(R.id.et_s_apellido);
        etEdad = findViewById(R.id.et_edad);
        spGenero = findViewById(R.id.sp_genero);
        etCorreo = findViewById(R.id.et_correo_reg);
        etTelefono = findViewById(R.id.et_telefono);
        etPais = findViewById(R.id.et_pais);
        etCiudad = findViewById(R.id.et_ciudad);
        etDireccion = findViewById(R.id.et_direccion);
        etContrasena = findViewById(R.id.et_contrasena_reg);
        cbTerminos = findViewById(R.id.cb_terminos);
        btnRegistrar = findViewById(R.id.btn_registrar_final);

        String[] opcionesGenero = {"Masculino", "Femenino", "Otro"};
        spGenero.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, opcionesGenero));

        cbTerminos.setOnCheckedChangeListener((buttonView, isChecked) -> btnRegistrar.setEnabled(isChecked));

        btnRegistrar.setOnClickListener(v -> registrarCliente());
    }

    private void registrarCliente() {
        String dni = etDni.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String contrasena = etContrasena.getText().toString().trim();

        if (dni.isEmpty() || correo.isEmpty() || contrasena.isEmpty()) {
            Toast.makeText(this, "DNI, Correo y Contraseña son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        RegistroClienteSolicitud solicitud = new RegistroClienteSolicitud(
                dni, etPNombre.getText().toString().trim(), etSNombre.getText().toString().trim(),
                etPApellido.getText().toString().trim(), etSApellido.getText().toString().trim(),
                Integer.parseInt(etEdad.getText().toString().isEmpty() ? "0" : etEdad.getText().toString()),
                spGenero.getText().toString(), correo, etTelefono.getText().toString().trim(),
                etPais.getText().toString().trim(), etCiudad.getText().toString().trim(),
                etDireccion.getText().toString().trim(), contrasena
        );

        btnRegistrar.setEnabled(false);
        RetrofitClient.getApiService().registrarCliente(solicitud).enqueue(new Callback<RegistroClienteRespuesta>() {
            @Override
            public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                btnRegistrar.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isExito()) {
                        Toast.makeText(ActividadRegistroCliente.this, "¡Registro exitoso!", Toast.LENGTH_LONG).show();
                        finish();
                    } else {
                        Toast.makeText(ActividadRegistroCliente.this, "Error: " + response.body().getMensaje(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    try {
                        String error = response.errorBody() != null ? response.errorBody().string() : "Error desconocido";
                        Log.e("REGISTRO_ERROR", error);
                        Toast.makeText(ActividadRegistroCliente.this, "Error en el servidor. Revisa Logcat.", Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        Toast.makeText(ActividadRegistroCliente.this, "Error de servidor", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {
                btnRegistrar.setEnabled(true);
                Toast.makeText(ActividadRegistroCliente.this, "Falla de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
