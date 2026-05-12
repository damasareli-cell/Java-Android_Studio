package com.example.bukanaapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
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
import com.example.bukanaapp.adapter.ComplementoGestionAdapter;
import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.Complemento;
import com.example.bukanaapp.model.RegistroClienteRespuesta;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActividadGestionComplementos extends AppCompatActivity implements ComplementoGestionAdapter.OnComplementoClickListener {

    private RecyclerView rvComplementos;
    private ComplementoGestionAdapter adapter;
    private List<Complemento> listaComplementos = new ArrayList<>();

    // Para manejar la imagen seleccionada en el diálogo
    private Uri uriImagenSeleccionada = null;
    private ImageView ivPreviewActual = null;

    private static final int PERMISSION_CODE = 201;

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
        setContentView(R.layout.actividad_gestion_complementos);

        rvComplementos = findViewById(R.id.rv_gestion_complementos);
        FloatingActionButton fab = findViewById(R.id.fab_agregar_complemento);

        rvComplementos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ComplementoGestionAdapter(listaComplementos, this);
        rvComplementos.setAdapter(adapter);

        fab.setOnClickListener(v -> {
            uriImagenSeleccionada = null;
            mostrarDialogoComplemento(null);
        });

        obtenerComplementos();
    }

    private void obtenerComplementos() {
        RetrofitClient.getApiService().getComplementos(null, null).enqueue(new Callback<List<Complemento>>() {
            @Override
            public void onResponse(Call<List<Complemento>> call, Response<List<Complemento>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaComplementos = response.body();
                    adapter.setComplementos(listaComplementos);
                }
            }

            @Override
            public void onFailure(Call<List<Complemento>> call, Throwable t) {
                Toast.makeText(ActividadGestionComplementos.this, "Error al obtener extras", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrarDialogoComplemento(Complemento c) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialogo_complemento, null);

        EditText etNombre = view.findViewById(R.id.et_extra_nombre);
        EditText etPrecio = view.findViewById(R.id.et_extra_precio);
        Button btnSeleccionarImg = view.findViewById(R.id.btn_seleccionar_imagen_complemento);
        ivPreviewActual = view.findViewById(R.id.iv_preview_complemento);

        if (c != null) {
            builder.setTitle("Editar Extra");
            etNombre.setText(c.getNombre());
            etPrecio.setText(String.valueOf(c.getPrecio()));
            // Mostrar imagen actual si tiene
            if (c.getImagen() != null && !c.getImagen().isEmpty()) {
                Glide.with(this).load(c.getImagen()).into(ivPreviewActual);
            }
        } else {
            builder.setTitle("Nuevo Extra");
        }

        btnSeleccionarImg.setOnClickListener(v -> abrirGaleriaConPermiso());

        builder.setView(view);
        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String nombre = etNombre.getText().toString().trim();
            String precioStr = etPrecio.getText().toString().trim();

            if (nombre.isEmpty() || precioStr.isEmpty()) {
                Toast.makeText(this, "Complete nombre y precio", Toast.LENGTH_SHORT).show();
                return;
            }

            if (c == null) {
                // CREAR nuevo complemento
                guardarNuevoComplemento(nombre, precioStr);
            } else {
                // ACTUALIZAR complemento existente
                actualizarComplemento(c.getId(), nombre, precioStr);
            }
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void guardarNuevoComplemento(String nombre, String precioStr) {
        RequestBody rbNombre = RequestBody.create(MediaType.parse("text/plain"), nombre);
        RequestBody rbPrecio = RequestBody.create(MediaType.parse("text/plain"), precioStr);

        MultipartBody.Part fotoPart = null;
        if (uriImagenSeleccionada != null) {
            fotoPart = uriToMultipart(uriImagenSeleccionada, "foto", "complemento.jpg");
        }

        final MultipartBody.Part fotoFinal = fotoPart;
        RetrofitClient.getApiService().crearComplemento(rbNombre, rbPrecio, fotoFinal)
                .enqueue(new Callback<RegistroClienteRespuesta>() {
                    @Override
                    public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                        if (response.isSuccessful()) {
                            uriImagenSeleccionada = null;
                            obtenerComplementos();
                            Toast.makeText(ActividadGestionComplementos.this, "✅ Extra guardado", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(ActividadGestionComplementos.this, "Error al guardar", Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {
                        Toast.makeText(ActividadGestionComplementos.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void actualizarComplemento(int id, String nombre, String precioStr) {
        if (uriImagenSeleccionada != null) {
            MultipartBody.Part fotoPart = uriToMultipart(uriImagenSeleccionada, "foto", "complemento.jpg");
            if (fotoPart != null) {
                RequestBody rbNombre = RequestBody.create(MediaType.parse("text/plain"), nombre);
                RequestBody rbPrecio = RequestBody.create(MediaType.parse("text/plain"), precioStr);

                RetrofitClient.getApiService().actualizarComplementoConImagen(id, rbNombre, rbPrecio, fotoPart)
                        .enqueue(new Callback<RegistroClienteRespuesta>() {
                            @Override
                            public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                                if (response.isSuccessful()) {
                                    uriImagenSeleccionada = null;
                                    obtenerComplementos();
                                    Toast.makeText(ActividadGestionComplementos.this, "✅ Extra actualizado con imagen", Toast.LENGTH_SHORT).show();
                                }
                            }
                            @Override
                            public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {}
                        });
                return;
            }
        }

        // Sin nueva imagen → actualizar solo texto
        RetrofitClient.getApiService().actualizarComplemento(id, nombre, precioStr)
                .enqueue(new Callback<RegistroClienteRespuesta>() {
                    @Override
                    public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                        if (response.isSuccessful()) {
                            uriImagenSeleccionada = null;
                            obtenerComplementos();
                            Toast.makeText(ActividadGestionComplementos.this, "✅ Extra actualizado", Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {}
                });
    }

    /**
     * Convierte cualquier URI (galería, servidor, emulador) en un MultipartBody.Part
     * usando ContentResolver para leer los bytes — funciona en TODAS las versiones Android.
     */
    private MultipartBody.Part uriToMultipart(Uri uri, String fieldName, String fileName) {
        try {
            java.io.InputStream is = getContentResolver().openInputStream(uri);
            if (is == null) return null;

            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }
            is.close();
            byte[] imageBytes = baos.toByteArray();

            String mimeType = getContentResolver().getType(uri);
            if (mimeType == null) mimeType = "image/jpeg";

            RequestBody requestFile = RequestBody.create(MediaType.parse(mimeType), imageBytes);
            return MultipartBody.Part.createFormData(fieldName, fileName, requestFile);

        } catch (Exception e) {
            Toast.makeText(this, "No se pudo leer la imagen: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private void abrirGaleriaConPermiso() {

        String permiso = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                ? Manifest.permission.READ_MEDIA_IMAGES
                : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED) {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            galleryLauncher.launch(intent);
        } else {
            ActivityCompat.requestPermissions(this, new String[]{permiso}, PERMISSION_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            galleryLauncher.launch(intent);
        } else {
            Toast.makeText(this, "Permiso de galería rechazado", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void onEditarClick(Complemento c) {
        uriImagenSeleccionada = null;
        mostrarDialogoComplemento(c);
    }

    @Override
    public void onEliminarClick(int id) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Extra")
                .setMessage("¿Deseas eliminar este complemento?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    RetrofitClient.getApiService().eliminarComplemento(id)
                            .enqueue(new Callback<RegistroClienteRespuesta>() {
                                @Override
                                public void onResponse(Call<RegistroClienteRespuesta> call, Response<RegistroClienteRespuesta> response) {
                                    if (response.isSuccessful()) {
                                        obtenerComplementos();
                                        Toast.makeText(ActividadGestionComplementos.this, "Extra eliminado", Toast.LENGTH_SHORT).show();
                                    }
                                }

                                @Override
                                public void onFailure(Call<RegistroClienteRespuesta> call, Throwable t) {}
                            });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
