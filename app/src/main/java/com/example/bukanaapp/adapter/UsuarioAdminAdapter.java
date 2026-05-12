package com.example.bukanaapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bukanaapp.R;
import com.example.bukanaapp.model.UsuarioAdmin;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class UsuarioAdminAdapter extends RecyclerView.Adapter<UsuarioAdminAdapter.ViewHolder> {

    private List<UsuarioAdmin> listaOriginal;
    private List<UsuarioAdmin> listaFiltrada;
    private OnUserActionListener listener;

    public interface OnUserActionListener {
        void onEdit(UsuarioAdmin user);
        void onDelete(String dni);
    }

    public UsuarioAdminAdapter(List<UsuarioAdmin> lista, OnUserActionListener listener) {
        this.listaOriginal = lista;
        this.listaFiltrada = new ArrayList<>(lista);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_usuario_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UsuarioAdmin user = listaFiltrada.get(position);
        holder.tvNombre.setText(user.getNombreCompleto());
        holder.tvInfo.setText(user.getRol().toUpperCase() + " | DNI: " + user.getDni());
        
        holder.ivEdit.setOnClickListener(v -> listener.onEdit(user));
        holder.ivDelete.setOnClickListener(v -> listener.onDelete(user.getDni()));
    }

    @Override
    public int getItemCount() {
        return listaFiltrada.size();
    }

    public void filtrar(String query, String rol) {
        listaFiltrada = listaOriginal.stream()
            .filter(u -> (rol.equals("Todos") || u.getRol().equalsIgnoreCase(rol)))
            .filter(u -> (query.isEmpty() || u.getNombreCompleto().toLowerCase().contains(query.toLowerCase()) || u.getDni().contains(query)))
            .collect(Collectors.toList());
        notifyDataSetChanged();
    }

    public void setUsuarios(List<UsuarioAdmin> usuarios) {
        this.listaOriginal = usuarios;
        this.listaFiltrada = new ArrayList<>(usuarios);
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvInfo;
        ImageView ivEdit, ivDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tv_user_nombre);
            tvInfo = itemView.findViewById(R.id.tv_user_rol_dni);
            ivEdit = itemView.findViewById(R.id.iv_user_edit);
            ivDelete = itemView.findViewById(R.id.iv_user_delete);
        }
    }
}
