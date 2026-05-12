// C:/App_bukanas/app/src/main/java/com/example/bukanaapp/ActividadRecuperarPassword.java

package com.example.bukanaapp;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.RegistroClienteRespuesta;
import com.google.android.material.button.MaterialButton;
import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActividadRecuperarPassword extends AppCompatActivity {

    private static final String TAG = "BUKANA_DEBUG";
    private LinearLayout layoutPaso1, layoutPaso2, layoutPaso3;
    private EditText etCorreo, etOtp, etNuevaPass, etConfirmarPass;
    private MaterialButton btnEnviarOtp, btnValidarOtp, btnRestablecer;
    private String correoTemporal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_recuperar_password);

        // 1. Inicializar Vistas
        layoutPaso1 = findViewById(R.id.layout_paso1);
        layoutPaso2 = findViewById(R.id.layout_paso2);
        layoutPaso3 = findViewById(R.id.layout_paso3);
        etCorreo = findViewById(R.id.et_correo_recuperar);
        etOtp = findViewById(R.id.et_codigo_otp);
        etNuevaPass = findViewById(R.id.et_nueva_pass);
        etConfirmarPass = findViewById(R.id.et_confirmar_pass);
        btnEnviarOtp = findViewById(R.id.btn_enviar_otp);
        btnValidarOtp = findViewById(R.id.btn_validar_otp);
        btnRestablecer = findViewById(R.id.btn_restablecer_pass);

        // 2. Estado Inicial
        layoutPaso1.setVisibility(View.VISIBLE);
        layoutPaso2.setVisibility(View.GONE);
        layoutPaso3.setVisibility(View.GONE);

        // 3. Listeners
        btnEnviarOtp.setOnClickListener(v -> enviarCodigo());
        btnValidarOtp.setOnClickListener(v -> verificarCodigo());
        btnRestablecer.setOnClickListener(v -> restablecerContrasena());
    }

    private void enviarCodigo() {
        String correo = etCorreo.getText().toString().trim();
        if (correo.isEmpty()) {
            etCorreo.setError("Escribe tu correo");
            return;
        }

        btnEnviarOtp.setEnabled(false);
        btnEnviarOtp.setText("PROCESANDO...");
        correoTemporal = correo;

        Map<String, String> body = new HashMap<>();
        body.put("email", correo);

        Log.d(TAG, "Enviando petición a: password/enviar-otp con email: " + correo);

        RetrofitClient.getApiService().enviarOtp(body).enqueue(new Callback<RegistroClienteRespuesta>() {
            @Override
            public void onResponse(@NonNull Call<RegistroClienteRespuesta> call, @NonNull Response<RegistroClienteRespuesta> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Servidor respondió con éxito (200 OK)");
                    layoutPaso1.setVisibility(View.GONE);
                    layoutPaso2.setVisibility(View.VISIBLE);
                    Toast.makeText(ActividadRecuperarPassword.this, "Código enviado correctamente", Toast.LENGTH_SHORT).show();
                    iniciarTemporizador();
                } else {
                    btnEnviarOtp.setEnabled(true);
                    btnEnviarOtp.setText("ENVIAR CÓDIGO");
                    Log.e(TAG, "Error del servidor: " + response.code());
                    Toast.makeText(ActividadRecuperarPassword.this, "Error " + response.code() + ": El correo no existe o error en servidor", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<RegistroClienteRespuesta> call, @NonNull Throwable t) {
                btnEnviarOtp.setEnabled(true);
                btnEnviarOtp.setText("ENVIAR CÓDIGO");
                Log.e(TAG, "Falla de conexión: " + t.getMessage());
                Toast.makeText(ActividadRecuperarPassword.this, "Error de red: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void iniciarTemporizador() {
        new android.os.CountDownTimer(60000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                btnEnviarOtp.setText("Reenviar en: " + (millisUntilFinished / 1000) + "s");
                btnEnviarOtp.setEnabled(false);
            }

            @Override
            public void onFinish() {
                btnEnviarOtp.setText("ENVIAR CÓDIGO");
                btnEnviarOtp.setEnabled(true);
            }
        }.start();
    }

    private void verificarCodigo() {
        String otp = etOtp.getText().toString().trim();
        if (otp.length() < 6) {
            etOtp.setError("Faltan dígitos");
            return;
        }

        Map<String, String> body = new HashMap<>();
        body.put("email", correoTemporal);
        body.put("otp", otp);

        RetrofitClient.getApiService().validarOtp(body).enqueue(new Callback<RegistroClienteRespuesta>() {
            @Override
            public void onResponse(@NonNull Call<RegistroClienteRespuesta> call, @NonNull Response<RegistroClienteRespuesta> response) {
                if (response.isSuccessful()) {
                    layoutPaso2.setVisibility(View.GONE);
                    layoutPaso3.setVisibility(View.VISIBLE);
                } else {
                    Toast.makeText(ActividadRecuperarPassword.this, "Código incorrecto", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<RegistroClienteRespuesta> call, @NonNull Throwable t) {
                Toast.makeText(ActividadRecuperarPassword.this, "Error de red", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void restablecerContrasena() {
        String pass = etNuevaPass.getText().toString().trim();
        if (pass.length() < 6) {
            etNuevaPass.setError("Mínimo 6 caracteres");
            return;
        }

        Map<String, String> body = new HashMap<>();
        body.put("email", correoTemporal);
        body.put("otp", etOtp.getText().toString().trim());
        body.put("password", pass);

        RetrofitClient.getApiService().resetConOtp(body).enqueue(new Callback<RegistroClienteRespuesta>() {
            @Override
            public void onResponse(@NonNull Call<RegistroClienteRespuesta> call, @NonNull Response<RegistroClienteRespuesta> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ActividadRecuperarPassword.this, "¡Éxito! Inicia sesión ahora", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(ActividadRecuperarPassword.this, "No se pudo actualizar", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<RegistroClienteRespuesta> call, @NonNull Throwable t) {
                Toast.makeText(ActividadRecuperarPassword.this, "Error de red", Toast.LENGTH_SHORT).show();
            }
        });
    }
}