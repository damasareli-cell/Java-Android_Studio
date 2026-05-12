package com.example.bukanaapp;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.LoginRequest;
import com.example.bukanaapp.model.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // PRUEBA RÁPIDA DE CONEXIÓN AL INICIAR
        // Reemplaza con un correo y contraseña válidos en tu BD
        realizarLoginPrueba("admin@restaurante.com", "password123");
    }

    private void realizarLoginPrueba(String correo, String pass) {
        LoginRequest request = new LoginRequest(correo, pass);
        
        RetrofitClient.getApiService().login(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();
                    Toast.makeText(MainActivity.this, "Login Exitoso: " + loginResponse.getNombre() + " (" + loginResponse.getRol() + ")", Toast.LENGTH_LONG).show();
                    Log.d("API_TEST", "Rol recibido: " + loginResponse.getRol());
                } else {
                    Toast.makeText(MainActivity.this, "Error: Credenciales inválidas", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Log.e("API_TEST", "Error de conexión: " + t.getMessage());
                Toast.makeText(MainActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
