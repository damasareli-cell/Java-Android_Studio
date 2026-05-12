package com.example.bukanaapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bukanaapp.R;
import com.example.bukanaapp.model.Complemento;
import com.example.bukanaapp.util.MonedaUtil;

import java.util.List;

public class ComplementoGestionAdapter extends RecyclerView.Adapter<ComplementoGestionAdapter.ViewHolder> {

    private List<Complemento> complementos;
    private OnComplementoClickListener listener;

    public interface OnComplementoClickListener {
        void onEditarClick(Complemento c);
        void onEliminarClick(int id);
    }

    public ComplementoGestionAdapter(List<Complemento> complementos, OnComplementoClickListener listener) {
        this.complementos = complementos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_complemento_gestion, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Complemento c = complementos.get(position);
        holder.tvNombre.setText(c.getNombre());
        holder.tvPrecio.setText(MonedaUtil.formatearLempiras(c.getPrecio()));

        Glide.with(holder.itemView.getContext())
                .load(c.getImagen())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.ivIcono);

        holder.btnEditar.setOnClickListener(v -> listener.onEditarClick(c));
        holder.btnEliminar.setOnClickListener(v -> listener.onEliminarClick(c.getId()));
    }

    @Override
    public int getItemCount() {
        return complementos.size();
    }

    public void setComplementos(List<Complemento> lista) {
        this.complementos = lista;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvPrecio;
        ImageView ivIcono;
        ImageButton btnEditar, btnEliminar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tv_gestion_extra_nombre);
            tvPrecio = itemView.findViewById(R.id.tv_gestion_extra_precio);
            ivIcono = itemView.findViewById(R.id.iv_gestion_extra_foto);
            btnEditar = itemView.findViewById(R.id.btn_gestion_extra_editar);
            btnEliminar = itemView.findViewById(R.id.btn_gestion_extra_eliminar);
        }
    }
}
