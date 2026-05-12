package com.example.bukanaapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bukanaapp.R;
import com.example.bukanaapp.model.Categoria;

import java.util.List;

public class CategoriaAdapter extends RecyclerView.Adapter<CategoriaAdapter.CategoriaViewHolder> {

    private List<Categoria> categorias;
    private OnCategoriaClickListener listener;

    public interface OnCategoriaClickListener {
        void onEditClick(Categoria categoria);
        void onDeleteClick(Categoria categoria);
        void onManageExtrasClick(Categoria categoria);
    }

    public CategoriaAdapter(List<Categoria> categorias, OnCategoriaClickListener listener) {
        this.categorias = categorias;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoriaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_categoria, parent, false);
        return new CategoriaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoriaViewHolder holder, int position) {
        Categoria categoria = categorias.get(position);
        holder.tvNombre.setText(categoria.getNombre());
        holder.tvDescripcion.setText(categoria.getDescripcion());

        holder.btnEditar.setOnClickListener(v -> listener.onEditClick(categoria));
        holder.btnEliminar.setOnClickListener(v -> listener.onDeleteClick(categoria));
        holder.btnExtras.setOnClickListener(v -> listener.onManageExtrasClick(categoria));
    }

    @Override
    public int getItemCount() {
        return (categorias != null) ? categorias.size() : 0;
    }

    public void setCategorias(List<Categoria> categorias) {
        this.categorias = categorias;
        notifyDataSetChanged();
    }

    static class CategoriaViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvDescripcion;
        ImageButton btnEditar, btnEliminar, btnExtras;

        public CategoriaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tv_nombre_categoria);
            tvDescripcion = itemView.findViewById(R.id.tv_descripcion_categoria);
            btnEditar = itemView.findViewById(R.id.btn_editar_cat);
            btnEliminar = itemView.findViewById(R.id.btn_eliminar_cat);
            btnExtras = itemView.findViewById(R.id.btn_gestionar_extras_cat);
        }
    }
}
