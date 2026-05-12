package com.example.bukanaapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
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

import com.bumptech.glide.Glide;
import com.example.bukanaapp.adapter.CategoriaAdapter;
import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.Categoria;
import com.example.bukanaapp.model.Complemento;
import com.example.bukanaapp.model.RegistroClienteRespuesta;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActividadGestionCategorias extends AppCompatActivity implements CategoriaAdapter.OnCategoriaClickListener {

    private RecyclerView rvCategorias;
    private CategoriaAdapter adapter;
    private FloatingActionButton fabAgregar;
    private List<Categoria> listaCategorias = new ArrayList<>();

    private Uri uriImagenSeleccionada = null;
    private ImageView ivPreviewActual = null;
    private static final int PERMISSION_CODE = 301;

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    uriImagenSeleccionada = result.getData().getData();
                    if (ivPreviewActual != null) {
                        ivPreviewActual.setImageURI(uriImagenSeleccionada);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_gestion_categorias);

        rvCategorias = findViewById(R.id.rv_categorias);
        fabAgregar = findViewById(R.id.fab_agregar_categoria);

        rvCategorias.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CategoriaAdapter(listaCategorias, this);
        rvCategorias.setAdapter(adapter);

        fabAgregar.setOnClickListener(v -> {
            uriImagenSeleccionada = null;
            mostrarDialogoCategoria(null);
        });

        obtenerCategorias();
    }

    private void obtenerCategorias() {
        RetrofitClient.getApiService().getCategorias().enqueue(new Callback<List<Categoria>>() {
            @Override
            public void onResponse(Call<List<Categoria>> call, Response<List<Categoria>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaCategorias = response.body();
                    adapter.setCategorias(listaCategorias);
                }
            }

            @Override
            public void onFailure(Call<List<Categoria>> call, Throwable t) {
                Toast.makeText(ActividadGestionCategorias.this, "Error al obtener categorías", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrarDialogoCategoria(Categoria categoriaExistente) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialogo_categoria, null);

        EditText etNombre = view.findViewById(R.id.et_nombre_cat);
        EditText etDescripcion = view.findViewById(R.id.et_descripcion_cat);
        Button btnSeleccionarImg = view.findViewById(R.id.btn_seleccionar_imagen_cat);
        ivPreviewActual = view.findViewById(R.id.iv_preview_categoria);

        if (categoriaExistente != null) {
            builder.setTitle("Editar Categoría");
            etNombre.setText(categoriaExistente.getNombre());
            etDescripcion.setText(categoriaExistente.getDescripcion());
            if (categoriaExistente.getImagen() != null && !categoriaExistente.getImagen().isEmpty()) {
                Glide.with(this).load(categoriaExistente.getImagen()).into(ivPreviewActual);
            }
        } else {
            builder.setTitle("Nueva Categoría");
        }

        btnSeleccionarImg.setOnClickListener(v -> abrirGaleria());

        builder.setView(view);
        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String nombre = etNombre.getText().toString().trim();
            String descripcion = etDescripcion.getText().toString().trim();

            if (nombre.isEmpty()) {
                Toast.makeText(this, "El nombre es requerido", Toast.LENGTH_SHORT).show();
                return;
            }

            if (categoriaExistente == null) {
                if (uriImagenSeleccionada != null) {
                    crearCategoriaConImagen(nombre, descripcion);
                } else {
                    crearCategoria(new Categoria(0, nombre, descripcion, "activa"));
                }
            } else {
                if (uriImagenSeleccionada != null) {
                    actualizarCategoriaConImagen(categoriaExistente.getId(), nombre, descripcion);
                } else {
                    categoriaExistente.setNombre(nombre);
                    categoriaExistente.setDescripcion(descripcion);
                    actualizarCategoria(categoriaExistente);
                }
            }
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void crearCategoria(Categoria nueva) {
        RetrofitClient.getApiService().crearCategoria(nueva).enqueue(new Callback<RegistroClienteRespuesta>() {
            @Override
            public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                if (response.isSuccessful()) {
                    obtenerCategorias();
                    Toast.makeText(ActividadGestionCategorias.this, "✅ Categoría creada", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {
                Toast.makeText(ActividadGestionCategorias.this, "Error al crear categoría", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void crearCategoriaConImagen(String nombre, String descripcion) {
        MultipartBody.Part fotoPart = uriToMultipart(uriImagenSeleccionada, "foto", "categoria.jpg");
        if (fotoPart == null) return;

        RequestBody rbNombre = RequestBody.create(MediaType.parse("text/plain"), nombre);
        RequestBody rbDescripcion = RequestBody.create(MediaType.parse("text/plain"), descripcion);

        RetrofitClient.getApiService().crearCategoriaConImagen(rbNombre, rbDescripcion, fotoPart)
                .enqueue(new Callback<RegistroClienteRespuesta>() {
                    @Override
                    public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                        if (response.isSuccessful()) {
                            uriImagenSeleccionada = null;
                            obtenerCategorias();
                            Toast.makeText(ActividadGestionCategorias.this, "✅ Categoría creada con imagen", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {
                        Toast.makeText(ActividadGestionCategorias.this, "Error de red", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void actualizarCategoria(Categoria cat) {
        RetrofitClient.getApiService().actualizarCategoria(cat.getId(), cat)
                .enqueue(new Callback<RegistroClienteRespuesta>() {
                    @Override
                    public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                        if (response.isSuccessful()) {
                            obtenerCategorias();
                            Toast.makeText(ActividadGestionCategorias.this, "✅ Categoría actualizada", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {
                        Toast.makeText(ActividadGestionCategorias.this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void actualizarCategoriaConImagen(int id, String nombre, String descripcion) {
        MultipartBody.Part fotoPart = uriToMultipart(uriImagenSeleccionada, "foto", "categoria.jpg");
        if (fotoPart == null) return;

        RequestBody rbNombre = RequestBody.create(MediaType.parse("text/plain"), nombre);
        RequestBody rbDescripcion = RequestBody.create(MediaType.parse("text/plain"), descripcion);

        RetrofitClient.getApiService().actualizarCategoriaConImagen(id, rbNombre, rbDescripcion, fotoPart)
                .enqueue(new Callback<RegistroClienteRespuesta>() {
                    @Override
                    public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                        if (response.isSuccessful()) {
                            uriImagenSeleccionada = null;
                            obtenerCategorias();
                            Toast.makeText(ActividadGestionCategorias.this, "✅ Categoría actualizada con imagen", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {}
                });
    }

    private void abrirGaleria() {
        String permiso = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                ? Manifest.permission.READ_MEDIA_IMAGES
                : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED) {
            Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            galleryLauncher.launch(intent);
        } else {
            ActivityCompat.requestPermissions(this, new String[]{permiso}, PERMISSION_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            galleryLauncher.launch(intent);
        }
    }

    private MultipartBody.Part uriToMultipart(Uri uri, String fieldName, String fileName) {
        try {
            InputStream is = getContentResolver().openInputStream(uri);
            if (is == null) return null;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) baos.write(buffer, 0, bytesRead);
            is.close();
            String mimeType = getContentResolver().getType(uri);
            if (mimeType == null) mimeType = "image/jpeg";
            RequestBody requestFile = RequestBody.create(MediaType.parse(mimeType), baos.toByteArray());
            return MultipartBody.Part.createFormData(fieldName, fileName, requestFile);
        } catch (Exception e) {
            Toast.makeText(this, "No se pudo leer la imagen", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    @Override
    public void onEditClick(Categoria categoria) {
        uriImagenSeleccionada = null;
        mostrarDialogoCategoria(categoria);
    }

    @Override
    public void onDeleteClick(Categoria categoria) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar")
                .setMessage("¿Desea eliminar la categoría " + categoria.getNombre() + "?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    RetrofitClient.getApiService().eliminarCategoria(categoria.getId())
                            .enqueue(new Callback<RegistroClienteRespuesta>() {
                                @Override
                                public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                                    if (response.isSuccessful()) {
                                        obtenerCategorias();
                                        Toast.makeText(ActividadGestionCategorias.this, "Categoría eliminada", Toast.LENGTH_SHORT).show();
                                    }
                                }
                                @Override
                                public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {}
                            });
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    public void onManageExtrasClick(Categoria categoria) {
        RetrofitClient.getApiService().getComplementos(null, null).enqueue(new Callback<List<Complemento>>() {
            @Override
            public void onResponse(Call<List<Complemento>> call, Response<List<Complemento>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mostrarDialogoAsignarExtras(categoria, response.body());
                }
            }
            @Override
            public void onFailure(Call<List<Complemento>> call, Throwable t) {
                Toast.makeText(ActividadGestionCategorias.this, "Error al cargar extras", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrarDialogoAsignarExtras(Categoria categoria, List<Complemento> todos) {
        String[] nombres = new String[todos.size()];
        boolean[] checkedItems = new boolean[todos.size()];
        List<Integer> seleccionados = new ArrayList<>();

        for (int i = 0; i < todos.size(); i++) {
            nombres[i] = todos.get(i).getNombre() + " (L." + todos.get(i).getPrecio() + ")";
            checkedItems[i] = false;
        }

        new AlertDialog.Builder(this)
                .setTitle("Extras para: " + categoria.getNombre())
                .setMultiChoiceItems(nombres, checkedItems, (dialog, which, isChecked) -> checkedItems[which] = isChecked)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    for (int i = 0; i < checkedItems.length; i++) {
                        if (checkedItems[i]) seleccionados.add(todos.get(i).getId());
                    }
                    guardarRelacionExtras(categoria.getId(), seleccionados);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void guardarRelacionExtras(int categoriaId, List<Integer> extrasIds) {
        String jsonIds = new com.google.gson.Gson().toJson(extrasIds);
        RetrofitClient.getApiService().asignarExtrasACategoria(categoriaId, jsonIds)
                .enqueue(new Callback<RegistroClienteRespuesta>() {
                    @Override
                    public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(ActividadGestionCategorias.this, "Extras actualizados", Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {}
                });
    }
}
