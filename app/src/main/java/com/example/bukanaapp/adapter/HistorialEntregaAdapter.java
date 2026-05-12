package com.example.bukanaapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bukanaapp.R;
import com.example.bukanaapp.model.Pedido;

import java.util.List;
import java.util.Locale;

public class HistorialEntregaAdapter extends RecyclerView.Adapter<HistorialEntregaAdapter.ViewHolder> {

    private List<Pedido> pedidos;

    public HistorialEntregaAdapter(List<Pedido> pedidos) {
        this.pedidos = pedidos;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_historial_entrega, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pedido pedido = pedidos.get(position);
        holder.tvId.setText(String.format(Locale.getDefault(), "Pedido #%d", pedido.getId()));
        holder.tvEstado.setText(pedido.getEstado().toUpperCase());
        holder.tvCliente.setText("Cliente: " + pedido.getCliente_nombre());
        holder.tvTotal.setText(String.format(Locale.getDefault(), "Total: $%.2f", pedido.getTotal()));
        holder.tvFecha.setText("Finalizado el: " + pedido.getFecha());
    }

    @Override
    public int getItemCount() {
        return pedidos.size();
    }

    public void setPedidos(List<Pedido> pedidos) {
        this.pedidos = pedidos;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvId, tvEstado, tvCliente, tvTotal, tvFecha;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tv_historial_id);
            tvEstado = itemView.findViewById(R.id.tv_historial_estado);
            tvCliente = itemView.findViewById(R.id.tv_historial_cliente);
            tvTotal = itemView.findViewById(R.id.tv_historial_total);
            tvFecha = itemView.findViewById(R.id.tv_historial_fecha);
        }
    }
}
