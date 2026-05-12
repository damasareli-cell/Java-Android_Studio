package com.example.bukanaapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.UsuarioPerfil;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PerfilFragment extends Fragment {

    private TextView tvNombre, tvDni, tvCorreo, tvTelefono, tvDireccion, tvCiudad, tvPuntos;
    private Button btnCerrarSesion, btnConfig;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_perfil, container, false);

        tvNombre = view.findViewById(R.id.tv_perfil_nombre);
        tvDni = view.findViewById(R.id.tv_perfil_dni);
        tvCorreo = view.findViewById(R.id.tv_perfil_correo);
        tvTelefono = view.findViewById(R.id.tv_perfil_telefono);
        tvDireccion = view.findViewById(R.id.tv_perfil_direccion);
        tvCiudad = view.findViewById(R.id.tv_perfil_ciudad);
        tvPuntos = view.findViewById(R.id.tv_perfil_puntos);
        btnConfig = view.findViewById(R.id.btn_ir_configuracion);
        btnCerrarSesion = view.findViewById(R.id.btn_cerrar_sesion_perfil);

        cargarDatosPerfil();

        btnConfig.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ActividadConfiguracion.class);
            startActivity(intent);
        });

        btnCerrarSesion.setOnClickListener(v -> cerrarSesion());

        return view;
    }

    private void cargarDatosPerfil() {
        SharedPreferences prefs = getActivity().getSharedPreferences("SesionBukana", Context.MODE_PRIVATE);
        String dni = prefs.getString("dni", null);

        if (dni != null) {
            RetrofitClient.getApiService().obtenerPerfil(dni).enqueue(new Callback<UsuarioPerfil>() {
                @Override
                public void onResponse(Call<UsuarioPerfil> call, Response<UsuarioPerfil> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        UsuarioPerfil perfil = response.body();
                        tvNombre.setText(perfil.getNombreCompleto());
                        tvDni.setText("DNI: " + perfil.getDni());
                        tvCorreo.setText(perfil.getCorreo());
                        tvTelefono.setText(perfil.getTelefono());
                        tvDireccion.setText(perfil.getDireccion());
                        tvCiudad.setText(perfil.getCiudad() + ", " + perfil.getPais());
                        tvPuntos.setText(perfil.getPuntos() + " BukanaPoints");
                    }
                }

                @Override
                public void onFailure(Call<UsuarioPerfil> call, Throwable t) {
                    Toast.makeText(getContext(), "Error al cargar perfil", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void cerrarSesion() {
        SharedPreferences prefs = getActivity().getSharedPreferences("SesionBukana", Context.MODE_PRIVATE);
        prefs.edit().clear().apply();

        Intent intent = new Intent(getActivity(), ActividadLogin.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
