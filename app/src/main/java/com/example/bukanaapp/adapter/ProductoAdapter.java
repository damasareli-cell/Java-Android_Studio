package com.example.bukanaapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bukanaapp.R;
import com.example.bukanaapp.model.Producto;

import java.util.List;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    private List<Producto> productos;
    private OnProductoClickListener listener;

    public interface OnProductoClickListener {
        void onEditarClick(Producto producto);
        void onEliminarClick(int id);
        void onExtrasClick(Producto producto);
    }

    public ProductoAdapter(List<Producto> productos, OnProductoClickListener listener) {
        this.productos = productos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_producto_gestion, parent, false);
        return new ProductoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = productos.get(position);
        holder.tvNombre.setText(producto.getNombre());
        holder.tvCategoria.setText(producto.getCategoria_nombre());
        holder.tvStock.setText("Stock: " + producto.getStock());
        holder.tvPrecio.setText("$" + String.format("%.2f", producto.getPrecio()));

        Glide.with(holder.itemView.getContext())
                .load(producto.getImagen())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.stat_notify_error)
                .into(holder.ivProducto);

        holder.ivEditar.setOnClickListener(v -> listener.onEditarClick(producto));
        holder.ivEliminar.setOnClickListener(v -> listener.onEliminarClick(producto.getId()));
        holder.ivExtras.setOnClickListener(v -> listener.onExtrasClick(producto));
    }

    @Override
    public int getItemCount() {
        return productos.size();
    }

    public void setProductos(List<Producto> productos) {
        this.productos = productos;
        notifyDataSetChanged();
    }

    static class ProductoViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvCategoria, tvStock, tvPrecio;
        ImageView ivProducto, ivEditar, ivEliminar, ivExtras;

        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tv_nombre_p);
            tvCategoria = itemView.findViewById(R.id.tv_categoria_p);
            tvStock = itemView.findViewById(R.id.tv_stock_p);
            tvPrecio = itemView.findViewById(R.id.tv_precio_p);
            ivProducto = itemView.findViewById(R.id.iv_producto);
            ivEditar = itemView.findViewById(R.id.iv_editar_p);
            ivEliminar = itemView.findViewById(R.id.iv_eliminar_p);
            ivExtras = itemView.findViewById(R.id.iv_extras_p);
        }
    }
}
