package com.example.bukanaapp;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.CarritoItem;
import com.example.bukanaapp.model.DetalleReservaSolicitud;
import com.example.bukanaapp.model.RegistroClienteRespuesta;
import com.example.bukanaapp.model.ReservaSolicitud;
import com.example.bukanaapp.util.CarritoManager;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActividadReserva extends AppCompatActivity {

    private EditText etFecha, etHora, etPersonas;
    private TextView tvComida;
    private MaterialButton btnConfirmar, btnElegirComida;
    private List<DetalleReservaSolicitud> detallesComida = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_reserva);

        etFecha = findViewById(R.id.et_fecha_reserva);
        etHora = findViewById(R.id.et_hora_reserva);
        etPersonas = findViewById(R.id.et_cantidad_personas);
        tvComida = findViewById(R.id.tv_comida_seleccionada);
        btnConfirmar = findViewById(R.id.btn_confirmar_reserva);
        btnElegirComida = findViewById(R.id.btn_seleccionar_comida);

        etFecha.setOnClickListener(v -> mostrarDatePicker());
        etHora.setOnClickListener(v -> mostrarTimePicker());
        
        btnElegirComida.setOnClickListener(v -> {
            Toast.makeText(this, "Agrega productos al carrito y vuelve aquí", Toast.LENGTH_LONG).show();
            finish(); 
        });

        revisarComidaAnticipada();
        btnConfirmar.setOnClickListener(v -> realizarReservacion());
    }

    private void revisarComidaAnticipada() {
        List<CarritoItem> items = CarritoManager.getInstance(this).getItems();
        if (!items.isEmpty()) {
            tvComida.setText("Tienes " + items.size() + " productos seleccionados del carrito.");
            for (CarritoItem item : items) {
                detallesComida.add(new DetalleReservaSolicitud(
                        item.getProducto().getId(),
                        item.getCantidad(),
                        item.getProducto().getPrecio(),
                        item.getSubtotal()
                ));
            }
        }
    }

    private void mostrarDatePicker() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dpd = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            etFecha.setText(String.format(Locale.getDefault(), "%d-%02d-%02d", year, month + 1, dayOfMonth));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        
        // BLOQUEAR FECHAS PASADAS: Establecer la fecha mínima como la fecha actual
        dpd.getDatePicker().setMinDate(c.getTimeInMillis());
        
        dpd.show();
    }

    private void mostrarTimePicker() {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            etHora.setText(String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute));
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }

    private void realizarReservacion() {
        String fecha = etFecha.getText().toString();
        String hora = etHora.getText().toString();
        String personasStr = etPersonas.getText().toString();

        if (fecha.isEmpty() || hora.isEmpty() || personasStr.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences("SesionBukana", Context.MODE_PRIVATE);
        String dni = prefs.getString("dni", null);

        ReservaSolicitud solicitud = new ReservaSolicitud(
                dni, fecha, hora, Integer.parseInt(personasStr), detallesComida
        );

        btnConfirmar.setEnabled(false);
        RetrofitClient.getApiService().realizarReserva(solicitud).enqueue(new Callback<RegistroClienteRespuesta>() {
            @Override
            public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                if (response.isSuccessful() && response.body().isExito()) {
                    Toast.makeText(ActividadReserva.this, "¡Reserva exitosa!", Toast.LENGTH_LONG).show();
                    CarritoManager.getInstance().limpiarCarrito();
                    finish();
                } else {
                    btnConfirmar.setEnabled(true);
                    Toast.makeText(ActividadReserva.this, "Error al reservar", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {
                btnConfirmar.setEnabled(true);
                Toast.makeText(ActividadReserva.this, "Error de red", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
