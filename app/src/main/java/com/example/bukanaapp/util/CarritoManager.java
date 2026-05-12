package com.example.bukanaapp.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.bukanaapp.model.CarritoItem;
import com.example.bukanaapp.model.Complemento;
import com.example.bukanaapp.model.Producto;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class CarritoManager {
    private static CarritoManager instance;
    private List<CarritoItem> items;
    private final SharedPreferences prefs;
    private final Gson gson;
    private static final String PREF_NAME = "CarritoBukana";
    private static final String KEY_ITEMS = "items_carrito";

    private CarritoManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        cargarDeDisco();
    }

    public static synchronized CarritoManager getInstance(Context context) {
        if (instance == null) {
            instance = new CarritoManager(context.getApplicationContext());
        }
        return instance;
    }

    // Sobrecarga para cuando ya sabemos que la instancia existe
    public static CarritoManager getInstance() {
        return instance;
    }

    private void cargarDeDisco() {
        String json = prefs.getString(KEY_ITEMS, null);
        if (json == null) {
            items = new ArrayList<>();
        } else {
            Type type = new TypeToken<List<CarritoItem>>() {}.getType();
            items = gson.fromJson(json, type);
        }
    }

    private void guardarEnDisco() {
        String json = gson.toJson(items);
        prefs.edit().putString(KEY_ITEMS, json).apply();
    }

    // Método COMPATIBLE (Para que no se cierre la App en otros botones)
    public void agregarProducto(Producto producto, int cantidad) {
        agregarProducto(producto, cantidad, new ArrayList<>(), "");
    }

    public void agregarProducto(Producto producto, int cantidad, List<Complemento> seleccionados) {
        agregarProducto(producto, cantidad, seleccionados, "");
    }

    public void agregarProducto(Producto producto, int cantidad, List<Complemento> seleccionados, String notas) {
        // Si tiene los mismos complementos Y las mismas notas, sumamos cantidad.
        // Si no, agregamos una nueva fila.
        for (CarritoItem item : items) {
            if (item.getProducto().getId() == producto.getId() && 
                sonMismosComplementos(item.getComplementos(), seleccionados) &&
                item.getNotas().equals(notas)) {
                
                item.setCantidad(item.getCantidad() + cantidad);
                guardarEnDisco();
                return;
            }
        }
        items.add(new CarritoItem(producto, cantidad, seleccionados, notas));
        guardarEnDisco();
    }

    private boolean sonMismosComplementos(List<Complemento> c1, List<Complemento> c2) {
        if (c1.size() != c2.size()) return false;
        // Comparación simple de IDs
        for (Complemento comp1 : c1) {
            boolean encontrado = false;
            for (Complemento comp2 : c2) {
                if (comp1.getId() == comp2.getId()) {
                    encontrado = true;
                    break;
                }
            }
            if (!encontrado) return false;
        }
        return true;
    }

    public List<CarritoItem> getItems() {
        return items;
    }

    public void eliminarItem(int position) {
        if (position >= 0 && position < items.size()) {
            items.remove(position);
            guardarEnDisco();
        }
    }

    public void eliminarItemPorProductoId(int productoId) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getProducto().getId() == productoId) {
                items.remove(i);
                guardarEnDisco();
                return;
            }
        }
    }

    public double getTotal() {
        double total = 0;
        for (CarritoItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    public void limpiarCarrito() {
        items.clear();
        guardarEnDisco();
    }
}
