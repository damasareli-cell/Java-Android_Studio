package com.example.bukanaapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bukanaapp.R;
import com.example.bukanaapp.model.DetallePedidoSolicitud;

import java.util.List;
import java.util.Locale;

public class DetalleFacturaAdapter extends RecyclerView.Adapter<DetalleFacturaAdapter.ViewHolder> {

    private List<DetallePedidoSolicitud> items;

    public DetalleFacturaAdapter(List<DetallePedidoSolicitud> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_detalle_factura, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DetallePedidoSolicitud item = items.get(position);
        holder.tvCantidad.setText(String.valueOf(item.getCantidad()));
        holder.tvNombre.setText("Producto ID: " + item.getProducto_id()); // Laravel puede enviar el nombre si haces JOIN
        holder.tvPrecio.setText(String.format(Locale.getDefault(), "$%.2f", item.getPrecio_unitario()));
        holder.tvSubtotal.setText(String.format(Locale.getDefault(), "$%.2f", item.getSubtotal()));
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCantidad, tvNombre, tvPrecio, tvSubtotal;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCantidad = itemView.findViewById(R.id.tv_cant_item);
            tvNombre = itemView.findViewById(R.id.tv_nombre_item);
            tvPrecio = itemView.findViewById(R.id.tv_precio_item);
            tvSubtotal = itemView.findViewById(R.id.tv_subtotal_item);
        }
    }
}
