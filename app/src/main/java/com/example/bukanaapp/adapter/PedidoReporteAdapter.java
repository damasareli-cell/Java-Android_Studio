package com.example.bukanaapp.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.bukanaapp.R;
import com.example.bukanaapp.model.Pedido;
import java.util.ArrayList;
import java.util.List;

public class PedidoReporteAdapter extends RecyclerView.Adapter<PedidoReporteAdapter.ViewHolder> {
    private List<Pedido> pedidos = new ArrayList<>();

    public void setPedidos(List<Pedido> pedidos) {
        this.pedidos = pedidos;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pedido_reporte, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pedido p = pedidos.get(position);
        holder.tvId.setText("Pedido #" + p.getId());
        holder.tvTotal.setText("L. " + String.format("%.2f", p.getTotal()));
        holder.tvCliente.setText("Cliente: " + (p.getCliente_nombre() != null ? p.getCliente_nombre() : "---"));
        holder.tvFecha.setText("Fecha: " + p.getFecha());
        holder.tvProductos.setText("Resumen: " + (p.getProductos_nombres() != null ? p.getProductos_nombres() : "---"));
        
        holder.tvEstado.setText(p.getEstado().toUpperCase());
        
        // Colores según estado
        switch (p.getEstado().toLowerCase()) {
            case "pendiente": holder.tvEstado.setBackgroundColor(Color.parseColor("#FFC107")); break; // Amber
            case "pagado": holder.tvEstado.setBackgroundColor(Color.parseColor("#4CAF50")); break; // Green
            case "en_camino": holder.tvEstado.setBackgroundColor(Color.parseColor("#2196F3")); break; // Blue
            case "entregado": holder.tvEstado.setBackgroundColor(Color.parseColor("#8BC34A")); break; // Light Green
            default: holder.tvEstado.setBackgroundColor(Color.parseColor("#757575")); break;
        }
    }

    @Override
    public int getItemCount() {
        return pedidos.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvId, tvTotal, tvCliente, tvFecha, tvProductos, tvEstado;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tv_item_pedido_reporte_id);
            tvTotal = itemView.findViewById(R.id.tv_item_pedido_reporte_total);
            tvCliente = itemView.findViewById(R.id.tv_item_pedido_reporte_cliente);
            tvFecha = itemView.findViewById(R.id.tv_item_pedido_reporte_fecha);
            tvProductos = itemView.findViewById(R.id.tv_item_pedido_reporte_productos);
            tvEstado = itemView.findViewById(R.id.tv_item_pedido_reporte_estado);
        }
    }
}
