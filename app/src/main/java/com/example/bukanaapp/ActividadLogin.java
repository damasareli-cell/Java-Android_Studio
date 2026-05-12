package com.example.bukanaapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.LoginRequest;
import com.example.bukanaapp.model.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActividadLogin extends AppCompatActivity {

    private EditText etCorreo, etContrasena;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_login);

        etCorreo = findViewById(R.id.et_correo);
        etContrasena = findViewById(R.id.et_contrasena);
        Button btnIngresar = findViewById(R.id.btn_ingresar);
        TextView tvRegistrar = findViewById(R.id.tv_registrar);
        TextView tvOlvideContra = findViewById(R.id.tv_olvide_contra); 

        btnIngresar.setOnClickListener(v -> {
            String correo = etCorreo.getText().toString().trim();
            String contrasena = etContrasena.getText().toString().trim();
            if (!correo.isEmpty() && !contrasena.isEmpty()) {
                realizarLogin(correo, contrasena);
            } else {
                Toast.makeText(ActividadLogin.this, "Ingresa tus credenciales", Toast.LENGTH_SHORT).show();
            }
        });

        tvRegistrar.setOnClickListener(v -> {
            Intent intent = new Intent(ActividadLogin.this, ActividadRegistroCliente.class);
            startActivity(intent);
        });

        tvOlvideContra.setOnClickListener(v -> {
            Intent intent = new Intent(ActividadLogin.this, ActividadRecuperarPassword.class);
            startActivity(intent);
        });
    }

    private void realizarLogin(String correo, String contrasena) {
        RetrofitClient.getApiService().login(new LoginRequest(correo, contrasena)).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(@NonNull Call<LoginResponse> call, @NonNull Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    LoginResponse loginRes = response.body();
                    
                    // Verificamos si la app está deshabilitada (pero por seguridad, el backend filtra esto)
                    if (loginRes.getRol() != null && !loginRes.isAppActiva() && !loginRes.getRol().equalsIgnoreCase("admin")) {
                        mostrarAlertaBloqueo(loginRes.getMensajeBloqueo());
                        return;
                    }

                    guardarSesion(loginRes.getDni(), loginRes.getNombre(), loginRes.getRol());
                    redirigirSegunRol(loginRes.getRol(), loginRes.getNombre());
                } else if (response.code() == 403) {
                    // CASO: App desactivada o vacaciones (403 Forbidden)
                    try {
                        String errorJson = response.errorBody() != null ? response.errorBody().string() : "";
                        com.google.gson.JsonObject obj = new com.google.gson.JsonParser().parse(errorJson).getAsJsonObject();
                        String msg = obj.has("mensaje") ? obj.get("mensaje").getAsString() : "Acceso restringido";
                        mostrarAlertaBloqueo(msg);
                    } catch (Exception e) {
                        mostrarAlertaBloqueo("La aplicación se encuentra temporalmente fuera de servicio.");
                    }
                } else {
                    Toast.makeText(ActividadLogin.this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<LoginResponse> call, @NonNull Throwable t) {
                Toast.makeText(ActividadLogin.this, "Error de servidor", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrarAlertaBloqueo(String mensaje) {
        new AlertDialog.Builder(this)
                .setTitle("Acceso Restringido")
                .setMessage(mensaje != null ? mensaje : "La aplicación se encuentra temporalmente fuera de servicio.")
                .setPositiveButton("Entendido", null)
                .show();
    }

    private void guardarSesion(String dni, String nombre, String rol) {
        SharedPreferences sharedPref = getSharedPreferences("SesionBukana", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putString("dni", dni);
        editor.putString("nombre", nombre);
        editor.putString("rol", rol);
        editor.apply();
    }


    private void redirigirSegunRol(String rol, String nombre) {
        if (rol == null) return;
        
        Intent intent = null;
        if (rol.equalsIgnoreCase("admin")) intent = new Intent(ActividadLogin.this, ActividadAdmin.class);
        else if (rol.equalsIgnoreCase("cliente")) intent = new Intent(ActividadLogin.this, ActividadCliente.class);
        else if (rol.equalsIgnoreCase("recepcionista")) intent = new Intent(ActividadLogin.this, ActividadRecepcionista.class);
        else if (rol.equalsIgnoreCase("repartidor")) intent = new Intent(ActividadLogin.this, ActividadRepartidor.class);

        if (intent != null) {
            intent.putExtra("nombre", nombre);
            startActivity(intent);
            finish();
        }
    }



}