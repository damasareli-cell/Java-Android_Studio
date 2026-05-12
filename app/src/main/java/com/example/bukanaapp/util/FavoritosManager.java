package com.example.bukanaapp.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.bukanaapp.model.Producto;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class FavoritosManager {
    private static FavoritosManager instance;
    private List<Producto> favoritos;
    private final SharedPreferences prefs;
    private final Gson gson;
    private static final String PREF_NAME = "FavoritosBukana";
    private static final String KEY_FAVS = "items_favoritos";

    private FavoritosManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        cargarDeDisco();
    }

    public static synchronized FavoritosManager getInstance(Context context) {
        if (instance == null) {
            instance = new FavoritosManager(context.getApplicationContext());
        }
        return instance;
    }

    public static FavoritosManager getInstance() {
        return instance;
    }

    private void cargarDeDisco() {
        String json = prefs.getString(KEY_FAVS, null);
        if (json == null) {
            favoritos = new ArrayList<>();
        } else {
            Type type = new TypeToken<List<Producto>>() {}.getType();
            favoritos = gson.fromJson(json, type);
        }
    }

    private void guardarEnDisco() {
        String json = gson.toJson(favoritos);
        prefs.edit().putString(KEY_FAVS, json).apply();
    }

    public void alternarFavorito(Producto producto) {
        for (int i = 0; i < favoritos.size(); i++) {
            if (favoritos.get(i).getId() == producto.getId()) {
                favoritos.remove(i);
                guardarEnDisco();
                return;
            }
        }
        favoritos.add(producto);
        guardarEnDisco();
    }

    public boolean esFavorito(Producto producto) {
        for (Producto p : favoritos) {
            if (p.getId() == producto.getId()) return true;
        }
        return false;
    }

    public List<Producto> getFavoritos() {
        return favoritos;
    }
}
