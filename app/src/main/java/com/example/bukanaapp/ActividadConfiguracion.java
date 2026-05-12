package com.example.bukanaapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.slider.Slider;

public class ActividadConfiguracion extends AppCompatActivity {

    private SharedPreferences prefs;
    private MaterialSwitch switchOscuro, switchNotif;
    private Slider sliderFuente;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actividad_configuracion);

        prefs = getSharedPreferences("AjustesBukana", Context.MODE_PRIVATE);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_config);
        switchOscuro = findViewById(R.id.switch_modo_oscuro);
        switchNotif = findViewById(R.id.switch_notificaciones);
        sliderFuente = findViewById(R.id.slider_fuente);
        MaterialButton btnGuardar = findViewById(R.id.btn_guardar_ajustes);

        toolbar.setNavigationOnClickListener(v -> finish());

        // Cargar valores actuales
        cargarPreferencias();

        btnGuardar.setOnClickListener(v -> guardarPreferencias());
    }

    private void cargarPreferencias() {
        boolean modoOscuro = prefs.getBoolean("modo_oscuro", false);
        boolean notifActivas = prefs.getBoolean("notificaciones", true);
        float escalaFuente = prefs.getFloat("escala_fuente", 1.0f);

        switchOscuro.setChecked(modoOscuro);
        switchNotif.setChecked(notifActivas);

        // Ajuste de seguridad para evitar el cierre por decimales imprecisos
        // Forzamos el valor a pasos exactos de 0.2 (0.8, 1.0, 1.2, 1.4, 1.6)
        if (escalaFuente < 0.8f || escalaFuente > 1.6f) {
            escalaFuente = 1.0f;
        } else {
            escalaFuente = 0.8f + Math.round((escalaFuente - 0.8f) / 0.2f) * 0.2f;
        }

        sliderFuente.setValue(escalaFuente);
    }

    private void guardarPreferencias() {
        boolean modoOscuro = switchOscuro.isChecked();
        boolean notifActivas = switchNotif.isChecked();
        float escalaFuente = sliderFuente.getValue();

        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("modo_oscuro", modoOscuro);
        editor.putBoolean("notificaciones", notifActivas);
        editor.putFloat("escala_fuente", escalaFuente);
        editor.apply();

        // Aplicar modo oscuro inmediatamente
        if (modoOscuro) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        Toast.makeText(this, "Configuración guardada", Toast.LENGTH_SHORT).show();
    }
}
