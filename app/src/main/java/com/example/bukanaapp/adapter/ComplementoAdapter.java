package com.example.bukanaapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bukanaapp.R;
import com.example.bukanaapp.model.Complemento;

import java.util.List;

public class ComplementoAdapter extends RecyclerView.Adapter<ComplementoAdapter.ViewHolder> {

    private List<Complemento> lista;
    private OnComplementoClickListener listener;

    public interface OnComplementoClickListener {
        void onComplementoClick(Complemento complemento);
    }

    public ComplementoAdapter(List<Complemento> lista, OnComplementoClickListener listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_complemento, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Complemento c = lista.get(position);
        holder.tvNombre.setText(c.getNombre());
        holder.tvPrecio.setText("+ L." + String.format("%.2f", c.getPrecio()));
        
        // Cargar imagen con Glide si tienes la URL
        if (c.getImagen() != null && !c.getImagen().isEmpty()) {
            Glide.with(holder.itemView.getContext()).load(c.getImagen()).into(holder.ivImagen);
        }

        holder.cbSeleccion.setChecked(c.isSeleccionado());

        // Permitir seleccionar tocando todo el item o solo el checkbox
        View.OnClickListener clickListener = v -> {
            boolean nuevoEstado = !c.isSeleccionado();
            c.setSeleccionado(nuevoEstado);
            holder.cbSeleccion.setChecked(nuevoEstado);
            if (listener != null) listener.onComplementoClick(c);
        };

        holder.itemView.setOnClickListener(clickListener);
        holder.cbSeleccion.setOnClickListener(clickListener);
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvPrecio;
        ImageView ivImagen;
        CheckBox cbSeleccion;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tv_nombre_complemento);
            tvPrecio = itemView.findViewById(R.id.tv_precio_complemento);
            ivImagen = itemView.findViewById(R.id.iv_complemento);
            cbSeleccion = itemView.findViewById(R.id.cb_seleccion_complemento);
        }
    }
}
