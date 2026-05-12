package com.example.bukanaapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bukanaapp.R;
import com.example.bukanaapp.model.CarritoItem;
import com.example.bukanaapp.util.MonedaUtil;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.ViewHolder> {

    private List<CarritoItem> items;
    private OnCarritoClickListener listener;
    private Set<Integer> seleccionados = new HashSet<>();

    public void notificarEliminacion(int position) {
    }

    public interface OnCarritoClickListener {
        void onEliminarClick(int position);
        void onSeleccionChanged();
    }

    public CarritoAdapter(List<CarritoItem> items, OnCarritoClickListener listener) {
        this.items = items;
        this.listener = listener;
        // Por defecto todos seleccionados
        for (int i = 0; i < items.size(); i++) {
            seleccionados.add(i);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_carrito, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CarritoItem item = items.get(position);
        holder.tvNombre.setText(item.getProducto().getNombre());
        holder.tvPrecio.setText(MonedaUtil.formatearLempiras(item.getSubtotal()));
        holder.tvCantidad.setText("x" + item.getCantidad());

        Glide.with(holder.itemView.getContext())
                .load(item.getProducto().getImagen())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.ivFoto);

        holder.cbSeleccionar.setOnCheckedChangeListener(null);
        holder.cbSeleccionar.setChecked(seleccionados.contains(position));
        
        holder.cbSeleccionar.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) seleccionados.add(position);
            else seleccionados.remove(position);
            listener.onSeleccionChanged();
        });

        // Mostrar Complementos y Notas si existen
        StringBuilder sb = new StringBuilder();
        boolean hasContent = false;
        
        if (item.getComplementos() != null && !item.getComplementos().isEmpty()) {
            sb.append("+ ");
            for (int i = 0; i < item.getComplementos().size(); i++) {
                sb.append(item.getComplementos().get(i).getNombre());
                if (i < item.getComplementos().size() - 1) sb.append(", ");
            }
            hasContent = true;
        }

        if (item.getNotas() != null && !item.getNotas().isEmpty()) {
            if (hasContent) sb.append("\n");
            sb.append("Nota: ").append(item.getNotas());
            hasContent = true;
        }

        if (hasContent) {
            holder.tvComplementos.setText(sb.toString());
            holder.tvComplementos.setVisibility(View.VISIBLE);
        } else {
            holder.tvComplementos.setVisibility(View.GONE);
        }

        holder.btnEliminar.setOnClickListener(v -> listener.onEliminarClick(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public Set<Integer> getPosicionesSeleccionadas() {
        return seleccionados;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivFoto;
        TextView tvNombre, tvPrecio, tvCantidad, tvComplementos;
        ImageButton btnEliminar;
        CheckBox cbSeleccionar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivFoto = itemView.findViewById(R.id.iv_carrito_foto);
            tvNombre = itemView.findViewById(R.id.tv_carrito_nombre);
            tvPrecio = itemView.findViewById(R.id.tv_carrito_precio);
            tvCantidad = itemView.findViewById(R.id.tv_carrito_cantidad);
            tvComplementos = itemView.findViewById(R.id.tv_carrito_complementos);
            btnEliminar = itemView.findViewById(R.id.btn_carrito_eliminar);
            cbSeleccionar = itemView.findViewById(R.id.cb_carrito_seleccionar);
        }
    }
}
