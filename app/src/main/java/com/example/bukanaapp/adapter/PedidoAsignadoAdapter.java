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
import com.example.bukanaapp.util.MonedaUtil;

import java.util.List;
import java.util.Locale;

public class PedidoAsignadoAdapter extends RecyclerView.Adapter<PedidoAsignadoAdapter.ViewHolder> {

    private List<Pedido> pedidos;
    private OnPedidoAsignadoClickListener listener;

    public interface OnPedidoAsignadoClickListener {
        void onEntregadoClick(Pedido pedido);
    }

    public PedidoAsignadoAdapter(List<Pedido> pedidos, OnPedidoAsignadoClickListener listener) {
        this.pedidos = pedidos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pedido_asignado, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pedido pedido = pedidos.get(position);
        holder.tvId.setText(String.format(Locale.getDefault(), "Pedido #%d", pedido.getId()));
        holder.tvEstado.setText(pedido.getEstado().toUpperCase());
        holder.tvCliente.setText("Cliente: " + pedido.getCliente_nombre());
        holder.tvDireccion.setText("Dirección: " + pedido.getCliente_dni()); 
        holder.tvTotal.setText("Total: " + MonedaUtil.formatearLempiras(pedido.getTotal()));

        holder.btnEntregado.setOnClickListener(v -> listener.onEntregadoClick(pedido));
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
        TextView tvId, tvEstado, tvCliente, tvDireccion, tvTotal;
        Button btnEntregado;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tv_item_asignado_id);
            tvEstado = itemView.findViewById(R.id.tv_item_asignado_estado);
            tvCliente = itemView.findViewById(R.id.tv_item_asignado_cliente);
            tvDireccion = itemView.findViewById(R.id.tv_item_asignado_direccion);
            tvTotal = itemView.findViewById(R.id.tv_item_asignado_total);
            btnEntregado = itemView.findViewById(R.id.btn_marcar_entregado);
        }
    }
}
