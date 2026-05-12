package com.example.bukanaapp;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.bukanaapp.adapter.PedidoReporteAdapter;
import com.example.bukanaapp.api.ApiService;
import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.Pedido;
import com.example.bukanaapp.model.ReporteVentasResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.example.bukanaapp.util.MonedaUtil;
import com.google.android.material.datepicker.MaterialDatePicker;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointBackward;

public class ActividadReportesAdmin extends AppCompatActivity {
    private TextView tvTotalVentas, tvCantidadPedidos, tvFechaSeleccionada;
    private RecyclerView rvPedidos;
    private PedidoReporteAdapter adapter;
    private ApiService apiService;
    private String fechaFiltro = null; // Formato YYYY-MM-DD

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_reportes_admin);

        tvTotalVentas = findViewById(R.id.tv_total_ventas_hoy);
        tvCantidadPedidos = findViewById(R.id.tv_cantidad_pedidos_hoy);
        tvFechaSeleccionada = findViewById(R.id.tv_fecha_seleccionada);
        rvPedidos = findViewById(R.id.rv_todos_pedidos);
        findViewById(R.id.btn_cambiar_fecha).setOnClickListener(v -> mostrarCalendario());

        rvPedidos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PedidoReporteAdapter();
        rvPedidos.setAdapter(adapter);

        apiService = RetrofitClient.getApiService();

        // Inicialmente cargar con la fecha de hoy
        fechaFiltro = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        actualizarUIFecha();
        cargarDatos();
    }

    private void mostrarCalendario() {
        // Restringir para que solo se puedan elegir fechas pasadas o hoy
        CalendarConstraints constraints = new CalendarConstraints.Builder()
                .setValidator(DateValidatorPointBackward.now())
                .build();

        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Seleccionar Fecha")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .setCalendarConstraints(constraints)
                .build();

        datePicker.addOnPositiveButtonClickListener(selection -> {
            Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            calendar.setTimeInMillis(selection);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            fechaFiltro = sdf.format(calendar.getTime());
            
            actualizarUIFecha();
            cargarDatos();
        });

        datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
    }

    private void actualizarUIFecha() {
        tvFechaSeleccionada.setText("FECHA: " + fechaFiltro);
    }

    private void cargarDatos() {
        cargarReporteSummary(fechaFiltro);
        cargarTodosLosPedidos(fechaFiltro);
        cargarBestSellers();
    }

    private void cargarBestSellers() {
        LinearLayout container = findViewById(R.id.container_best_sellers);
        
        apiService.getBestSellers().enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    container.removeAllViews();
                    if (response.body().isEmpty()) {
                        TextView empty = new TextView(ActividadReportesAdmin.this);
                        empty.setText("No hay suficientes datos aún.");
                        empty.setTextSize(12);
                        empty.setGravity(android.view.Gravity.CENTER);
                        container.addView(empty);
                        return;
                    }

                    int rank = 1;
                    for (Map<String, Object> item : response.body()) {
                        TextView tv = new TextView(ActividadReportesAdmin.this);
                        String nombre = (String) item.get("nombre");
                        // Laravel SUM returns string in some cases, or double
                        String total = String.valueOf(item.get("total_vendido"));
                        
                        tv.setText(rank + ". " + nombre + " (" + total + " vendidos)");
                        tv.setPadding(0, 4, 0, 4);
                        tv.setTextColor(getResources().getColor(R.color.deep_charcoal));
                        tv.setTextSize(14);
                        container.addView(tv);
                        rank++;
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
            }
        });
    }

    private void cargarReporteSummary(String fecha) {
        apiService.getReporteVentasDia(fecha).enqueue(new Callback<ReporteVentasResponse>() {
            @Override
            public void onResponse(Call<ReporteVentasResponse> call, Response<ReporteVentasResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ReporteVentasResponse report = response.body();
                    tvTotalVentas.setText(MonedaUtil.formatearLempiras(report.getTotal_ventas()));
                    tvCantidadPedidos.setText(String.valueOf(report.getTotal_pedidos()));
                }
            }

            @Override
            public void onFailure(Call<ReporteVentasResponse> call, Throwable t) {
                Toast.makeText(ActividadReportesAdmin.this, "Error al cargar resumen: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cargarTodosLosPedidos(String fecha) {
        apiService.getTodosLosPedidos(fecha).enqueue(new Callback<List<Pedido>>() {
            @Override
            public void onResponse(Call<List<Pedido>> call, Response<List<Pedido>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setPedidos(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<Pedido>> call, Throwable t) {
                Toast.makeText(ActividadReportesAdmin.this, "Error al cargar pedidos: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
