package com.example.bukanaapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bukanaapp.R;
import com.example.bukanaapp.model.Pedido;

import java.util.List;
import java.util.Locale;

public class PedidoPendienteAdapter extends RecyclerView.Adapter<PedidoPendienteAdapter.ViewHolder> {

    private List<Pedido> pedidos;
    private OnAsignarClickListener listener;

    public interface OnAsignarClickListener {
        void onAsignarClick(Pedido pedido);
        void onStatusClick(Pedido pedido);
    }

    public PedidoPendienteAdapter(List<Pedido> pedidos, OnAsignarClickListener listener) {
        this.pedidos = pedidos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pedido_pendiente, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pedido pedido = pedidos.get(position);
        holder.tvId.setText(String.format(Locale.getDefault(), "Pedido #%d", pedido.getId()));
        holder.tvTotal.setText(String.format(Locale.getDefault(), "$%.2f", pedido.getTotal()));
        holder.tvCliente.setText(String.format("Cliente: %s", pedido.getCliente_nombre()));
        holder.tvFecha.setText(String.format("Fecha: %s", pedido.getFecha()));
        holder.tvProductos.setText(String.format("Productos: %s", 
                pedido.getProductos_nombres() != null ? pedido.getProductos_nombres() : "Sin detalle"));

        holder.btnAsignar.setOnClickListener(v -> listener.onAsignarClick(pedido));
        holder.btnActualizarEstado.setOnClickListener(v -> listener.onStatusClick(pedido));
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
        TextView tvId, tvTotal, tvCliente, tvFecha, tvProductos;
        Button btnAsignar, btnActualizarEstado;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tv_item_pedido_id);
            tvTotal = itemView.findViewById(R.id.tv_item_pedido_total);
            tvCliente = itemView.findViewById(R.id.tv_item_pedido_cliente);
            tvFecha = itemView.findViewById(R.id.tv_item_pedido_fecha);
            tvProductos = itemView.findViewById(R.id.tv_item_pedido_productos);
            btnAsignar = itemView.findViewById(R.id.btn_asignar_repartidor);
            btnActualizarEstado = itemView.findViewById(R.id.btn_actualizar_estado);
        }
    }
}
