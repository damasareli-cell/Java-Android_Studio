package com.example.bukanaapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bukanaapp.adapter.CategoriaClienteAdapter;
import com.example.bukanaapp.adapter.ProductoClienteAdapter;
import com.example.bukanaapp.api.RetrofitClient;
import com.example.bukanaapp.model.Categoria;
import com.example.bukanaapp.model.Producto;
import com.example.bukanaapp.util.FavoritosManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InicioFragment extends Fragment implements CategoriaClienteAdapter.OnCategoriaClickListener, ProductoClienteAdapter.OnProductoClickListener {

    private RecyclerView rvCategorias, rvProductos;
    private CategoriaClienteAdapter catAdapter;
    private ProductoClienteAdapter prodAdapter;
    private EditText etBuscar;

    private List<Categoria> listaCategorias = new ArrayList<>();
    private List<Producto> listaProductosOriginal = new ArrayList<>();
    private List<Producto> listaProductosFiltrados = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_inicio, container, false);

        rvCategorias = view.findViewById(R.id.rv_categorias_cliente);
        rvProductos = view.findViewById(R.id.rv_productos_cliente);
        etBuscar = view.findViewById(R.id.et_buscar_producto);

        rvCategorias.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        catAdapter = new CategoriaClienteAdapter(listaCategorias, this);
        rvCategorias.setAdapter(catAdapter);

        rvProductos.setLayoutManager(new GridLayoutManager(getContext(), 2));
        prodAdapter = new ProductoClienteAdapter(listaProductosFiltrados, this);
        rvProductos.setAdapter(prodAdapter);

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarProductos(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        cargarCategorias();
        cargarProductos();

        return view;
    }

    private void cargarCategorias() {
        RetrofitClient.getApiService().getCategorias().enqueue(new Callback<List<Categoria>>() {
            @Override
            public void onResponse(Call<List<Categoria>> call, Response<List<Categoria>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaCategorias.clear();
                    listaCategorias.add(new Categoria(0, "Todas", "Todos los productos", "activa"));
                    listaCategorias.addAll(response.body());
                    catAdapter.setLista(listaCategorias);
                }
            }
            @Override
            public void onFailure(Call<List<Categoria>> call, Throwable t) {
                if (getContext() != null) Toast.makeText(getContext(), "Error al cargar categorías", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cargarProductos() {
        // CORRECCIÓN: Pasamos "true" para que el cliente solo vea productos con stock disponible
        RetrofitClient.getApiService().getProductos("true").enqueue(new Callback<List<Producto>>() {
            @Override
            public void onResponse(Call<List<Producto>> call, Response<List<Producto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaProductosOriginal = response.body();
                    listaProductosFiltrados.clear();
                    listaProductosFiltrados.addAll(listaProductosOriginal);
                    prodAdapter.setLista(listaProductosFiltrados);
                }
            }
            @Override
            public void onFailure(Call<List<Producto>> call, Throwable t) {
                if (getContext() != null) Toast.makeText(getContext(), "Error al cargar productos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filtrarProductos(String texto) {
        List<Producto> filtrados = new ArrayList<>();
        for (Producto p : listaProductosOriginal) {
            if (p.getNombre().toLowerCase().contains(texto.toLowerCase())) {
                filtrados.add(p);
            }
        }
        prodAdapter.setLista(filtrados);
    }

    @Override
    public void onCategoriaClick(Categoria categoria) {
        if (categoria.getId() == 0) {
            prodAdapter.setLista(listaProductosOriginal);
        } else {
            List<Producto> filtrados = new ArrayList<>();
            for (Producto p : listaProductosOriginal) {
                if (p.getCategoria_id() == categoria.getId()) {
                    filtrados.add(p);
                }
            }
            prodAdapter.setLista(filtrados);
        }
    }

    @Override
    public void onProductoClick(Producto producto) {
        Intent intent = new Intent(getActivity(), ActividadDetalleProducto.class);
        intent.putExtra("id", producto.getId());
        intent.putExtra("nombre", producto.getNombre());
        intent.putExtra("descripcion", producto.getDescripcion());
        intent.putExtra("precio", producto.getPrecio());
        intent.putExtra("imagen", producto.getImagen());
        intent.putExtra("categoria_id", producto.getCategoria_id());
        startActivity(intent);
    }

    @Override
    public void onFavoritoClick(Producto producto) {
        FavoritosManager.getInstance().alternarFavorito(producto);
        Toast.makeText(getContext(), producto.getNombre() + " actualizado en favoritos", Toast.LENGTH_SHORT).show();
    }
}
