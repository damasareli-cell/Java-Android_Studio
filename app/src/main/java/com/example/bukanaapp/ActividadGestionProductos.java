package com.example.bukanaapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bukanaapp.adapter.ProductoAdapter;
import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.Categoria;
import com.example.bukanaapp.model.Producto;
import com.example.bukanaapp.model.RegistroClienteRespuesta;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActividadGestionProductos extends AppCompatActivity implements ProductoAdapter.OnProductoClickListener {

    private RecyclerView rvProductos;
    private ProductoAdapter adapter;
    private List<Producto> listaProductos = new ArrayList<>();
    private List<Categoria> listaCategorias = new ArrayList<>();

    private Uri uriImagenSeleccionada;
    private ImageView ivPreview;

    private static final int PERMISSION_CODE = 100;

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    uriImagenSeleccionada = result.getData().getData();
                    if (ivPreview != null) {
                        ivPreview.setImageURI(uriImagenSeleccionada);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_gestion_productos);

        rvProductos = findViewById(R.id.rv_productos);
        FloatingActionButton fabAgregar = findViewById(R.id.fab_agregar_producto);

        rvProductos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductoAdapter(listaProductos, this);
        rvProductos.setAdapter(adapter);

        fabAgregar.setOnClickListener(v -> mostrarDialogoProducto(null));

        obtenerCategorias();
        obtenerProductos();
    }

    private void obtenerCategorias() {
        RetrofitClient.getApiService().getCategorias().enqueue(new Callback<List<Categoria>>() {
            @Override
            public void onResponse(Call<List<Categoria>> call, Response<List<Categoria>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaCategorias = response.body();
                }
            }
            @Override
            public void onFailure(Call<List<Categoria>> call, Throwable t) {}
        });
    }

    private void obtenerProductos() {
        // CORRECCIÓN: Pasamos null para obtener todos los productos (sin filtrar por disponibilidad)
        RetrofitClient.getApiService().getProductos(null).enqueue(new Callback<List<Producto>>() {
            @Override
            public void onResponse(Call<List<Producto>> call, Response<List<Producto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaProductos = response.body();
                    adapter.setProductos(listaProductos);
                }
            }
            @Override
            public void onFailure(Call<List<Producto>> call, Throwable t) {
                Toast.makeText(ActividadGestionProductos.this, "Error al obtener productos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEditarClick(Producto p) {
        mostrarDialogoProducto(p);
    }

    @Override
    public void onEliminarClick(int id) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Producto")
                .setMessage("¿Estás seguro de que deseas eliminar este producto?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    RetrofitClient.getApiService().eliminarProducto(id).enqueue(new Callback<RegistroClienteRespuesta>() {
                        @Override
                        public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                            if (response.isSuccessful()) {
                                obtenerProductos();
                                Toast.makeText(ActividadGestionProductos.this, "Producto eliminado", Toast.LENGTH_SHORT).show();
                            }
                        }
                        @Override
                        public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {}
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDialogoProducto(Producto pExistente) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialogo_agregar_producto, null);
        
        EditText etNombre = view.findViewById(R.id.et_nombre_prod);
        EditText etDesc = view.findViewById(R.id.et_descripcion_prod);
        EditText etPrecio = view.findViewById(R.id.et_precio_prod);
        EditText etStock = view.findViewById(R.id.et_stock_prod);
        AutoCompleteTextView spCat = view.findViewById(R.id.sp_categorias_prod);
        ivPreview = view.findViewById(R.id.iv_preview_producto);
        Button btnSeleccionar = view.findViewById(R.id.btn_seleccionar_imagen);
        Button btnExtras = view.findViewById(R.id.btn_seleccionar_extras);

        final List<Integer> extrasSeleccionadosIds = new ArrayList<>();

        if (pExistente != null) {
            etNombre.setText(pExistente.getNombre());
            etDesc.setText(pExistente.getDescripcion());
            etPrecio.setText(String.valueOf(pExistente.getPrecio()));
            etStock.setText(String.valueOf(pExistente.getStock()));
            spCat.setText(pExistente.getCategoria_nombre());
        }

        btnExtras.setOnClickListener(v -> mostrarDialogoSeleccionMultipleExtras(extrasSeleccionadosIds));
        btnSeleccionar.setOnClickListener(v -> abrirGaleriaConPermiso());

        List<String> nombresCat = new ArrayList<>();
        for (Categoria c : listaCategorias) nombresCat.add(c.getNombre());
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, nombresCat);
        spCat.setAdapter(spinnerAdapter);

        builder.setView(view);
        builder.setPositiveButton(pExistente == null ? "Guardar" : "Actualizar", (dialog, which) -> {
            String nombre = etNombre.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();
            String precio = etPrecio.getText().toString().trim();
            String stock = etStock.getText().toString().trim();
            
            String seleccion = spCat.getText().toString();
            int idCat = -1;
            for (Categoria c : listaCategorias) {
                if (c.getNombre().equals(seleccion)) {
                    idCat = c.getId();
                    break;
                }
            }

            if (pExistente == null) {
                guardarProductoConImagen(nombre, desc, precio, stock, idCat, extrasSeleccionadosIds);
            } else {
                actualizarProducto(pExistente.getId(), nombre, desc, precio, stock, idCat, extrasSeleccionadosIds);
            }
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void mostrarDialogoSeleccionMultipleExtras(List<Integer> seleccionados) {
        RetrofitClient.getApiService().getComplementos(null, null).enqueue(new Callback<List<com.example.bukanaapp.model.Complemento>>() {
            @Override
            public void onResponse(Call<List<com.example.bukanaapp.model.Complemento>> call, Response<List<com.example.bukanaapp.model.Complemento>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<com.example.bukanaapp.model.Complemento> todos = response.body();
                    String[] nombres = new String[todos.size()];
                    boolean[] checkedItems = new boolean[todos.size()];
                    for (int i = 0; i < todos.size(); i++) {
                        nombres[i] = todos.get(i).getNombre();
                        for (Integer sId : seleccionados) {
                            if (sId.equals(todos.get(i).getId())) {
                                checkedItems[i] = true;
                                break;
                            }
                        }
                    }

                    new AlertDialog.Builder(ActividadGestionProductos.this)
                            .setTitle("Seleccionar Adicionales")
                            .setMultiChoiceItems(nombres, checkedItems, (dialog, which, isChecked) -> {
                                Integer id = todos.get(which).getId();
                                if (isChecked) seleccionados.add(id);
                                else seleccionados.remove(id);
                            })
                            .setPositiveButton("Listo", null)
                            .show();
                }
            }
            @Override
            public void onFailure(Call<List<com.example.bukanaapp.model.Complemento>> call, Throwable t) {}
        });
    }

    private void actualizarProducto(int id, String nombre, String desc, String precio, String stock, int idCat, List<Integer> extras) {
        String extrasJson = new com.google.gson.Gson().toJson(extras);
        RetrofitClient.getApiService().actualizarProducto(id, nombre, desc, precio, stock, idCat, extrasJson)
                .enqueue(new Callback<RegistroClienteRespuesta>() {
                    @Override
                    public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isExito()) {
                            obtenerProductos();
                            Toast.makeText(ActividadGestionProductos.this, "¡Producto actualizado!", Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {}
                });
    }

    private void guardarProductoConImagen(String nombre, String desc, String precio, String stock, int idCat, List<Integer> extras) {
        RequestBody rbNombre = RequestBody.create(MediaType.parse("text/plain"), nombre);
        RequestBody rbDesc = RequestBody.create(MediaType.parse("text/plain"), desc);
        RequestBody rbPrecio = RequestBody.create(MediaType.parse("text/plain"), precio);
        RequestBody rbStock = RequestBody.create(MediaType.parse("text/plain"), stock);
        RequestBody rbIdCat = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(idCat));
        RequestBody rbExtras = RequestBody.create(MediaType.parse("text/plain"), new com.google.gson.Gson().toJson(extras));

        if (uriImagenSeleccionada == null) {
            Toast.makeText(this, "Seleccione una imagen", Toast.LENGTH_SHORT).show();
            return;
        }

        String path = getRealPathFromURI(uriImagenSeleccionada);
        File file = new File(path);
        RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
        MultipartBody.Part bodyFoto = MultipartBody.Part.createFormData("foto", file.getName(), requestFile);

        RetrofitClient.getApiService().crearProductoConImagen(rbNombre, rbDesc, rbPrecio, rbStock, rbIdCat, bodyFoto, rbExtras)
                .enqueue(new Callback<RegistroClienteRespuesta>() {
                    @Override
                    public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                        if (response.isSuccessful()) {
                            obtenerProductos();
                            Toast.makeText(ActividadGestionProductos.this, "¡Producto guardado!", Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {}
                });
    }

    private void abrirGaleriaConPermiso() {
        String permiso = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) ? 
                Manifest.permission.READ_MEDIA_IMAGES : Manifest.permission.READ_EXTERNAL_STORAGE;
        if (ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED) {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            galleryLauncher.launch(intent);
        } else {
            ActivityCompat.requestPermissions(this, new String[]{permiso}, PERMISSION_CODE);
        }
    }

    private String getRealPathFromURI(Uri contentUri) {
        String[] proj = {MediaStore.Images.Media.DATA};
        try (Cursor cursor = getContentResolver().query(contentUri, proj, null, null, null)) {
            if (cursor == null) return null;
            int col = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            cursor.moveToFirst();
            return cursor.getString(col);
        } catch (Exception e) { return null; }
    }

    @Override
    public void onExtrasClick(Producto producto) {
        RetrofitClient.getApiService().getComplementos(null, null).enqueue(new Callback<List<com.example.bukanaapp.model.Complemento>>() {
            @Override
            public void onResponse(Call<List<com.example.bukanaapp.model.Complemento>> call, Response<List<com.example.bukanaapp.model.Complemento>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mostrarDialogoAsignarExtrasProducto(producto, response.body());
                }
            }
            @Override
            public void onFailure(Call<List<com.example.bukanaapp.model.Complemento>> call, Throwable t) {
                Toast.makeText(ActividadGestionProductos.this, "Error al cargar extras", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrarDialogoAsignarExtrasProducto(Producto producto, List<com.example.bukanaapp.model.Complemento> todos) {
        String[] nombres = new String[todos.size()];
        boolean[] checkedItems = new boolean[todos.size()];
        List<Integer> seleccionados = new ArrayList<>();

        for (int i = 0; i < todos.size(); i++) {
            nombres[i] = todos.get(i).getNombre() + " (L." + todos.get(i).getPrecio() + ")";
        }

        new AlertDialog.Builder(this)
                .setTitle("Extras para: " + producto.getNombre())
                .setMultiChoiceItems(nombres, checkedItems, (dialog, which, isChecked) -> checkedItems[which] = isChecked)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    for (int i = 0; i < checkedItems.length; i++) {
                        if (checkedItems[i]) seleccionados.add(todos.get(i).getId());
                    }
                    guardarExtrasProducto(producto.getId(), seleccionados);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void guardarExtrasProducto(int productoId, List<Integer> extrasIds) {
        String jsonIds = new com.google.gson.Gson().toJson(extrasIds);
        RetrofitClient.getApiService().asignarExtrasAProducto(productoId, jsonIds).enqueue(new Callback<RegistroClienteRespuesta>() {
            @Override
            public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ActividadGestionProductos.this, "Extras actualizados para el producto", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {
                Toast.makeText(ActividadGestionProductos.this, "Error de red", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
