package com.example.bukanaapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bukanaapp.adapter.ProductoClienteAdapter;
import com.example.bukanaapp.model.Producto;
import com.example.bukanaapp.util.FavoritosManager;

import java.util.List;

public class FavoritosFragment extends Fragment implements ProductoClienteAdapter.OnProductoClickListener {

    private RecyclerView rvFavoritos;
    private ProductoClienteAdapter adapter;
    private List<Producto> listaFavoritos;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favoritos, container, false);
        
        rvFavoritos = view.findViewById(R.id.rv_favoritos);
        rvFavoritos.setLayoutManager(new GridLayoutManager(getContext(), 2));
        
        cargarFavoritos();
        
        return view;
    }

    private void cargarFavoritos() {
        listaFavoritos = FavoritosManager.getInstance().getFavoritos();
        adapter = new ProductoClienteAdapter(listaFavoritos, this);
        rvFavoritos.setAdapter(adapter);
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
        adapter.notifyDataSetChanged();
        Toast.makeText(getContext(), "Eliminado de favoritos", Toast.LENGTH_SHORT).show();
    }
}
