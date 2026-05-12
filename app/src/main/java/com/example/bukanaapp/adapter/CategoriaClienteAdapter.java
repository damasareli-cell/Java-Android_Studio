package com.example.bukanaapp.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bukanaapp.R;
import com.example.bukanaapp.model.Categoria;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class CategoriaClienteAdapter extends RecyclerView.Adapter<CategoriaClienteAdapter.ViewHolder> {

    private List<Categoria> lista;
    private OnCategoriaClickListener listener;
    private int selectedPosition = -1;

    public interface OnCategoriaClickListener {
        void onCategoriaClick(Categoria categoria);
    }

    public CategoriaClienteAdapter(List<Categoria> lista, OnCategoriaClickListener listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_categoria_horizontal, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Categoria cat = lista.get(position);
        holder.tvNombre.setText(cat.getNombre());

        // Manejo de selección visual (Naranja si está seleccionado, Blanco si no)
        if (selectedPosition == position) {
            holder.card.setCardBackgroundColor(holder.itemView.getContext().getColor(R.color.orange_vibrant));
            holder.tvNombre.setTextColor(Color.WHITE);
            holder.ivIcono.setColorFilter(Color.WHITE);
        } else {
            holder.card.setCardBackgroundColor(Color.WHITE);
            holder.tvNombre.setTextColor(Color.BLACK);
            holder.ivIcono.setColorFilter(holder.itemView.getContext().getColor(R.color.orange_vibrant));
        }

        holder.itemView.setOnClickListener(v -> {
            int previousSelected = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(previousSelected);
            notifyItemChanged(selectedPosition);
            listener.onCategoriaClick(cat);
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public void setLista(List<Categoria> nuevaLista) {
        this.lista = nuevaLista;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre;
        ImageView ivIcono;
        MaterialCardView card;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tv_categoria_nombre_horiz);
            ivIcono = itemView.findViewById(R.id.iv_categoria_icono);
            card = itemView.findViewById(R.id.card_categoria);
        }
    }
}
