package com.example.bukanaapp;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bukanaapp.adapter.DetalleFacturaAdapter;
import com.example.bukanaapp.model.Factura;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class ActividadDetalleFactura extends AppCompatActivity {

    private TextView tvNumFactura, tvFecha, tvCliente, tvSubtotal, tvIsv, tvTotal;
    private RecyclerView rvItems;
    private MaterialButton btnCerrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_detalle_factura);

        // Inicializar vistas
        tvNumFactura = findViewById(R.id.tv_num_factura);
        tvFecha = findViewById(R.id.tv_fecha_factura);
        tvCliente = findViewById(R.id.tv_cliente_nombre);
        tvSubtotal = findViewById(R.id.tv_subtotal);
        tvIsv = findViewById(R.id.tv_isv);
        tvTotal = findViewById(R.id.tv_total_final);
        rvItems = findViewById(R.id.rv_items_factura);
        btnCerrar = findViewById(R.id.btn_cerrar_factura);

        // Configurar RecyclerView
        rvItems.setLayoutManager(new LinearLayoutManager(this));

        // Recibir datos de la factura
        Factura factura = (Factura) getIntent().getSerializableExtra("factura");
        if (factura != null) {
            mostrarDatosFactura(factura);
        }

        btnCerrar.setOnClickListener(v -> finish());
    }

    private void mostrarDatosFactura(Factura f) {
        tvNumFactura.setText("Factura #: " + String.format(Locale.getDefault(), "%06d", f.getId()));
        tvFecha.setText("Fecha: " + f.getFecha());
        tvCliente.setText("Cliente: " + (f.getClienteNombre() != null ? f.getClienteNombre() : "Consumidor Final"));
        
        tvSubtotal.setText(String.format(Locale.getDefault(), "Subtotal: $%.2f", f.getSubtotal()));
        tvIsv.setText(String.format(Locale.getDefault(), "ISV (15%%): $%.2f", f.getImpuesto()));
        tvTotal.setText(String.format(Locale.getDefault(), "TOTAL A PAGAR: $%.2f", f.getTotal()));

        // Configurar adaptador con los detalles
        if (f.getDetalles() != null) {
            DetalleFacturaAdapter adapter = new DetalleFacturaAdapter(f.getDetalles());
            rvItems.setAdapter(adapter);
        }
    }
}
