package com.example.bukanaapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bukanaapp.adapter.CarritoAdapter;
import com.example.bukanaapp.model.CarritoItem;
import com.example.bukanaapp.util.CarritoManager;
import com.example.bukanaapp.util.MonedaUtil;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class CarritoFragment extends Fragment implements CarritoAdapter.OnCarritoClickListener {

    private RecyclerView rvCarrito;
    private CarritoAdapter adapter;
    private TextView tvTotal;
    private MaterialButton btnPagar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_carrito, container, false);

        rvCarrito = view.findViewById(R.id.rv_carrito);
        tvTotal = view.findViewById(R.id.tv_total_carrito);
        btnPagar = view.findViewById(R.id.btn_pagar);

        rvCarrito.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new CarritoAdapter(CarritoManager.getInstance().getItems(), this);
        rvCarrito.setAdapter(adapter);

        actualizarTotal();

        btnPagar.setOnClickListener(v -> {
            Set<Integer> seleccionados = adapter.getPosicionesSeleccionadas();
            if (seleccionados.isEmpty()) {
                Toast.makeText(getContext(), "Selecciona al menos un producto", Toast.LENGTH_SHORT).show();
            } else {
                List<CarritoItem> todosLosItems = CarritoManager.getInstance().getItems();
                ArrayList<CarritoItem> elegidos = new ArrayList<>();
                for (int i : seleccionados) {
                    elegidos.add(todosLosItems.get(i));
                }

                // Pasamos los items seleccionados a la actividad de pago
                Intent intent = new Intent(getActivity(), ActividadConfirmarPedido.class);
                intent.putExtra("items_seleccionados", elegidos);
                startActivity(intent);
            }
        });

        return view;
    }

    // C:\App_bukanas\app\src\main\java\com\example\bukanaapp\CarritoFragment.java

    @Override
    public void onEliminarClick(int position) {
        // 1. Eliminar del manager
        CarritoManager.getInstance().eliminarItem(position);
        // 2. Avisar al adaptador para que corrija sus índices de selección
        adapter.notificarEliminacion(position);
        // 3. Recalcular total
        actualizarTotal();
    }

    private void actualizarTotal() {
        double total = 0;
        List<CarritoItem> items = CarritoManager.getInstance().getItems();
        Set<Integer> seleccionados = adapter.getPosicionesSeleccionadas();

        for (int i : seleccionados) {
            // Validación de seguridad para evitar el cierre de la app
            if (i >= 0 && i < items.size()) {
                total += items.get(i).getSubtotal();
            }
        }

        tvTotal.setText(MonedaUtil.formatearLempiras(total));
    }

    @Override
    public void onSeleccionChanged() {
        actualizarTotal();
    }
}
