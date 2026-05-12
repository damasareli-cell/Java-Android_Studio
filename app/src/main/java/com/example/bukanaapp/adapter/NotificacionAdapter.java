package com.example.bukanaapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.bukanaapp.R;
import com.example.bukanaapp.model.Notificacion;
import java.util.List;

public class NotificacionAdapter extends RecyclerView.Adapter<NotificacionAdapter.ViewHolder> {
    private List<Notificacion> lista;

    public NotificacionAdapter(List<Notificacion> lista) {
        this.lista = lista;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notificacion, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Notificacion n = lista.get(position);
        holder.tvTitulo.setText(n.getTitulo());
        holder.tvMensaje.setText(n.getMensaje());
        holder.tvFecha.setText(n.getFecha());
    }

    @Override
    public int getItemCount() { return lista.size(); }

    public void setLista(List<Notificacion> lista) {
        this.lista = lista;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvMensaje, tvFecha;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tv_notif_titulo);
            tvMensaje = itemView.findViewById(R.id.tv_notif_mensaje);
            tvFecha = itemView.findViewById(R.id.tv_notif_fecha);
        }
    }
}
