package com.example.bukanaapp;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.bukanaapp.model.Producto;
import com.example.bukanaapp.util.CarritoManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bukanaapp.adapter.ComplementoAdapter;
import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.Complemento;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActividadDetalleProducto extends AppCompatActivity {

    private ImageView ivImagen;
    private TextView tvNombre, tvPrecio, tvDescripcion, tvCantidad;
    private ImageButton btnBack, btnMas, btnMenos;
    private MaterialButton btnAgregar;
    private RecyclerView rvComplementos;
    private ComplementoAdapter adapter;
    private List<Complemento> listaComplementos = new ArrayList<>();
    
    private int cantidad = 1;
    private Producto productoActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_detalle_producto);

        // Inicializar vistas
        ivImagen = findViewById(R.id.iv_detalle_producto);
        tvNombre = findViewById(R.id.tv_detalle_nombre);
        tvPrecio = findViewById(R.id.tv_detalle_precio);
        tvDescripcion = findViewById(R.id.tv_detalle_descripcion);
        tvCantidad = findViewById(R.id.tv_cantidad);
        btnBack = findViewById(R.id.btn_back);
        btnMas = findViewById(R.id.btn_mas);
        btnMenos = findViewById(R.id.btn_menos);
        btnAgregar = findViewById(R.id.btn_agregar_carrito);
        rvComplementos = findViewById(R.id.rv_complementos);
        final android.widget.EditText etNotas = findViewById(R.id.et_detalle_notas);

        // Configurar RecyclerView
        rvComplementos.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));
        adapter = new ComplementoAdapter(listaComplementos, null);
        rvComplementos.setAdapter(adapter);

        // Recibir datos del Intent
        int id = getIntent().getIntExtra("id", 0);
        String nombre = getIntent().getStringExtra("nombre");
        String descripcion = getIntent().getStringExtra("descripcion");
        double precio = getIntent().getDoubleExtra("precio", 0.0);
        String imagen = getIntent().getStringExtra("imagen");
        int categoriaId = getIntent().getIntExtra("categoria_id", 0);

        // Crear objeto producto con los datos recibidos
        productoActual = new Producto(id, nombre, descripcion, precio, 0, imagen, categoriaId);

        // Mostrar datos
        tvNombre.setText(nombre);
        tvDescripcion.setText(descripcion);
        tvPrecio.setText(com.example.bukanaapp.util.MonedaUtil.formatearLempiras(precio));
        
        Glide.with(this)
                .load(imagen)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(ivImagen);

        // Cargar complementos desde la API filtrados por categoría y producto
        cargarComplementos(categoriaId, id);

        // Eventos
        btnBack.setOnClickListener(v -> finish());

        btnMas.setOnClickListener(v -> {
            cantidad++;
            tvCantidad.setText(String.valueOf(cantidad));
        });

        btnMenos.setOnClickListener(v -> {
            if (cantidad > 1) {
                cantidad--;
                tvCantidad.setText(String.valueOf(cantidad));
            }
        });

        btnAgregar.setOnClickListener(v -> {
            List<Complemento> seleccionados = new ArrayList<>();
            for (Complemento c : listaComplementos) {
                if (c.isSeleccionado()) {
                    seleccionados.add(c);
                }
            }

            String notas = etNotas.getText().toString().trim();
            CarritoManager.getInstance(this).agregarProducto(productoActual, cantidad, seleccionados, notas);
            Toast.makeText(this, "¡" + productoActual.getNombre() + " añadido al carrito!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void cargarComplementos(int categoriaId, int productoId) {
        RetrofitClient.getApiService().getComplementos(categoriaId, productoId).enqueue(new Callback<List<Complemento>>() {
            @Override
            public void onResponse(Call<List<Complemento>> call, Response<List<Complemento>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaComplementos.clear();
                    listaComplementos.addAll(response.body());
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<List<Complemento>> call, Throwable t) {
                Toast.makeText(ActividadDetalleProducto.this, "Error al cargar extras", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
