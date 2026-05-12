package com.example.bukanaapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bukanaapp.adapter.ComplementoAdapter;
import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.CarritoItem;
import com.example.bukanaapp.model.Complemento;
import com.example.bukanaapp.model.DetallePedidoSolicitud;
import com.example.bukanaapp.model.PedidoSolicitud;
import com.example.bukanaapp.model.RegistroClienteRespuesta;
import com.example.bukanaapp.model.StripeIntentRespuesta;
import com.example.bukanaapp.util.CarritoManager;
import com.example.bukanaapp.util.MonedaUtil;
import com.google.android.material.button.MaterialButton;

import com.stripe.android.PaymentConfiguration;
import com.stripe.android.paymentsheet.PaymentSheet;
import com.stripe.android.paymentsheet.PaymentSheetResult;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActividadConfirmarPedido extends AppCompatActivity {

    private EditText etDireccion;
    private RadioGroup rgMetodoPago;
    private MaterialButton btnConfirmar;
    private double montoTotal;
    private List<CarritoItem> itemsSeleccionados;

    private PaymentSheet paymentSheet;
    private String clientSecret;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_confirmar_pedido);

        // --- INICIALIZAR STRIPE CON TU LLAVE PÚBLICA ---
        PaymentConfiguration.init(this, "pk_test_51TJmSEFqetFxsnhf0tI59QLKKf6E6ey2sLAH47bJzxJdU3M8w0Rhrr9RhZV9omcsSC9vkk4qNxFKzBvDfxUVBBzn00FdiBiVFf");
        paymentSheet = new PaymentSheet(this, this::onPaymentSheetResult);

        etDireccion = findViewById(R.id.et_direccion_entrega);
        rgMetodoPago = findViewById(R.id.rg_metodo_pago);
        btnConfirmar = findViewById(R.id.btn_finalizar_pedido);
        TextView tvTotal = findViewById(R.id.tv_resumen_total);
        TextView tvSubtotalResumen = findViewById(R.id.tv_subtotal_productos);
        TextView tvEnvio = findViewById(R.id.tv_costo_envio);
        RecyclerView rvResumenExtras = findViewById(R.id.rv_resumen_complementos);

        itemsSeleccionados = (List<CarritoItem>) getIntent().getSerializableExtra("items_seleccionados");
        if (itemsSeleccionados == null) {
            CarritoManager manager = CarritoManager.getInstance(this);
            itemsSeleccionados = (manager != null) ? manager.getItems() : new ArrayList<>();
        }
        
        if (itemsSeleccionados == null) {
            itemsSeleccionados = new ArrayList<>();
        }

        montoTotal = 0;
        double subtotalProductos = 0;
        double costoEnvio = 50.00;

        if (itemsSeleccionados != null) {
            for (CarritoItem item : itemsSeleccionados) {
                subtotalProductos += item.getSubtotal();
            }
        }

        montoTotal = subtotalProductos + costoEnvio;

        tvSubtotalResumen.setText("$ " + String.format("%.2f", subtotalProductos));
        tvEnvio.setText("$ " + String.format("%.2f", costoEnvio));
        tvTotal.setText("Total a pagar: $ " + String.format("%.2f", montoTotal));

        List<Complemento> todosLosExtras = new ArrayList<>();
        for (CarritoItem item : itemsSeleccionados) {
            if (item.getComplementos() != null) {
                todosLosExtras.addAll(item.getComplementos());
            }
        }
        rvResumenExtras.setAdapter(new ComplementoAdapter(todosLosExtras, null));

        rgMetodoPago.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_tarjeta) {
                findViewById(R.id.cv_mensaje_tarjeta).setVisibility(View.VISIBLE);
                btnConfirmar.setText("Proceder al Pago");
            } else {
                findViewById(R.id.cv_mensaje_tarjeta).setVisibility(View.GONE);
                btnConfirmar.setText("Finalizar Pedido");
            }
        });

        btnConfirmar.setOnClickListener(v -> validarYEnviar());
    }

    private void validarYEnviar() {
        String direccion = etDireccion.getText().toString().trim();
        if (direccion.isEmpty()) {
            Toast.makeText(this, "Ingresa la dirección", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedId = rgMetodoPago.getCheckedRadioButtonId();

        if (selectedId == R.id.rb_tarjeta) {
            // PROCESO STRIPE
            btnConfirmar.setEnabled(false);
            Toast.makeText(this, "Contactando servidor de pago...", Toast.LENGTH_SHORT).show();

            RetrofitClient.getApiService().crearPaymentIntent(montoTotal).enqueue(new Callback<StripeIntentRespuesta>() {
                @Override
                public void onResponse(Call<StripeIntentRespuesta> call, Response<StripeIntentRespuesta> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isExito()) {
                        clientSecret = response.body().getClientSecret();
                        
                        if (clientSecret == null || clientSecret.trim().isEmpty()) {
                            btnConfirmar.setEnabled(true);
                            Toast.makeText(ActividadConfirmarPedido.this, "El servidor no regresó un token válido de Stripe", Toast.LENGTH_LONG).show();
                            return;
                        }

                        try {
                            // Configuración visual del formulario
                            PaymentSheet.Configuration configuration = new PaymentSheet.Configuration.Builder("Bukanas App")
                                    .build();
                            
                            // Levantar el Bottom Sheet oficial de Stripe
                            paymentSheet.presentWithPaymentIntent(clientSecret, configuration);
                        } catch (Exception e) {
                            btnConfirmar.setEnabled(true);
                            Toast.makeText(ActividadConfirmarPedido.this, "Falla en Stripe: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    } else {
                        btnConfirmar.setEnabled(true);
                        String errorMsg = (response.body() != null && response.body().getMensaje() != null) 
                                ? response.body().getMensaje() : "Error al generar pasarela de Stripe";
                        Toast.makeText(ActividadConfirmarPedido.this, errorMsg, Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<StripeIntentRespuesta> call, Throwable t) {
                    btnConfirmar.setEnabled(true);
                    Toast.makeText(ActividadConfirmarPedido.this, "Falla de red con servidor", Toast.LENGTH_SHORT).show();
                }
            });

        } else {
            // EFECTIVO TRADICIONAL
            enviarPedido(direccion, "efectivo");
        }
    }

    // CallBack de Stripe (cuando se cierra o procesa la tarjeta)
    private void onPaymentSheetResult(final PaymentSheetResult paymentSheetResult) {
        if (paymentSheetResult instanceof PaymentSheetResult.Completed) {
            Toast.makeText(this, "¡Pago con Tarjeta Exitoso!", Toast.LENGTH_SHORT).show();
            // Facturar y limpiar carrito
            enviarPedido(etDireccion.getText().toString().trim(), "tarjeta");
        } else if (paymentSheetResult instanceof PaymentSheetResult.Canceled) {
            btnConfirmar.setEnabled(true);
            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Pago Cancelado")
                .setMessage("Se canceló la pasarela o Stripe la cerró automáticamente.")
                .setPositiveButton("OK", null)
                .show();
        } else if (paymentSheetResult instanceof PaymentSheetResult.Failed) {
            Throwable error = ((PaymentSheetResult.Failed) paymentSheetResult).getError();
            btnConfirmar.setEnabled(true);
            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Stripe Error Nativo")
                .setMessage("Razón exacta del crasheo en Stripe:\n\n" + error.getMessage())
                .setPositiveButton("Cerrar", null)
                .show();
        }
    }

    private void enviarPedido(String direccion, String metodo) {
        SharedPreferences prefs = getSharedPreferences("SesionBukana", Context.MODE_PRIVATE);
        String dni = prefs.getString("dni", null);

        List<DetallePedidoSolicitud> detalles = new ArrayList<>();
        for (CarritoItem item : itemsSeleccionados) {
            detalles.add(new DetallePedidoSolicitud(
                    item.getProducto().getId(),
                    item.getCantidad(),
                    item.getProducto().getPrecio(),
                    item.getSubtotal(),
                    item.getComplementos(),
                    item.getNotas()
            ));
        }

        PedidoSolicitud solicitud = new PedidoSolicitud(dni, montoTotal, direccion, metodo, detalles);

        btnConfirmar.setEnabled(false);
        RetrofitClient.getApiService().realizarPedido(solicitud).enqueue(new Callback<RegistroClienteRespuesta>() {
            @Override
            public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isExito()) {
                    // Limpiar carrito
                    for (CarritoItem item : itemsSeleccionados) {
                        CarritoManager.getInstance().eliminarItemPorProductoId(item.getProducto().getId());
                    }

                    if (response.body().getFactura() == null) {
                        new androidx.appcompat.app.AlertDialog.Builder(ActividadConfirmarPedido.this)
                                .setTitle("¡Pedido Confirmado!")
                                .setMessage("Tu pedido ha sido registrado con éxito.\n\nPodrás ver tu factura una vez que realices el pago en efectivo al repartidor.")
                                .setCancelable(false)
                                .setPositiveButton("OK", (dialog, which) -> finish())
                                .show();
                    } else {
                        Toast.makeText(ActividadConfirmarPedido.this, "¡Pedido facturado correctamente!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(ActividadConfirmarPedido.this, ActividadDetalleFactura.class);
                        intent.putExtra("factura", response.body().getFactura());
                        startActivity(intent);
                        finish();
                    }
                } else {
                    btnConfirmar.setEnabled(true);
                    Toast.makeText(ActividadConfirmarPedido.this, "Error en el pedido", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {
                btnConfirmar.setEnabled(true);
                Toast.makeText(ActividadConfirmarPedido.this, "Falla de red", Toast.LENGTH_SHORT).show();
            }
        });
    }
}