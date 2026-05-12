package com.example.bukanaapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bukanaapp.R;
import com.example.bukanaapp.model.Producto;

import java.util.List;

public class ProductoClienteAdapter extends RecyclerView.Adapter<ProductoClienteAdapter.ViewHolder> {

    private List<Producto> lista;
    private OnProductoClickListener listener;

    public interface OnProductoClickListener {
        void onProductoClick(Producto producto);
        void onFavoritoClick(Producto producto);
    }

    public ProductoClienteAdapter(List<Producto> lista, OnProductoClickListener listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_producto_cliente, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Producto p = lista.get(position);
        holder.tvNombre.setText(p.getNombre());
        holder.tvPrecio.setText(String.format("L. %.2f", p.getPrecio()));

        Glide.with(holder.itemView.getContext())
                .load(p.getImagen())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.ivImagen);

        // LÓGICA DE STOCK: Mostrar aviso rojo si no hay
        if (p.getStock() <= 0) {
            holder.tvNoDisponible.setVisibility(View.VISIBLE);
            holder.itemView.setAlpha(0.5f); // Se ve más pálido
            holder.itemView.setOnClickListener(null); // No se puede abrir el detalle
        } else {
            holder.tvNoDisponible.setVisibility(View.GONE);
            holder.itemView.setAlpha(1.0f);
            holder.itemView.setOnClickListener(v -> listener.onProductoClick(p));
        }

        holder.btnFavorito.setOnClickListener(v -> listener.onFavoritoClick(p));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public void setLista(List<Producto> nuevaLista) {
        this.lista = nuevaLista;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImagen;
        TextView tvNombre, tvPrecio, tvNoDisponible;
        ImageButton btnFavorito;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImagen = itemView.findViewById(R.id.iv_producto_cliente);
            tvNombre = itemView.findViewById(R.id.tv_nombre_producto_cliente);
            tvPrecio = itemView.findViewById(R.id.tv_precio_producto_cliente);
            tvNoDisponible = itemView.findViewById(R.id.tv_no_disponible);
            btnFavorito = itemView.findViewById(R.id.btn_favorito_item);
        }
    }
}
