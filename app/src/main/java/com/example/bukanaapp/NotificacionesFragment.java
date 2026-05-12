package com.example.bukanaapp;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.bukanaapp.adapter.NotificacionAdapter;
import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.Notificacion;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotificacionesFragment extends Fragment {
    private RecyclerView rv;
    private NotificacionAdapter adapter;
    private List<Notificacion> lista = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_notificaciones, container, false);
        rv = v.findViewById(R.id.rv_notificaciones);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new NotificacionAdapter(lista);
        rv.setAdapter(adapter);
        
        cargarNotificaciones();
        return v;
    }

    private void cargarNotificaciones() {
        String dni = getContext().getSharedPreferences("SesionBukana", Context.MODE_PRIVATE).getString("dni", null);
        if (dni != null) {
            RetrofitClient.getApiService().getNotificaciones(dni).enqueue(new Callback<List<Notificacion>>() {
                @Override
                public void onResponse(Call<List<Notificacion>> call, Response<List<Notificacion>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        lista = response.body();
                        adapter.setLista(lista);
                    }
                }
                @Override
                public void onFailure(Call<List<Notificacion>> call, Throwable t) {
                    Toast.makeText(getContext(), "Error al cargar notificaciones", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
