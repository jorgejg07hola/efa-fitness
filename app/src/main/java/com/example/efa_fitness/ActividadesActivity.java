package com.example.efa_fitness;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Arrays;

public class ActividadesActivity extends AppCompatActivity {

    private ArrayList<Actividad> actividades;
    private ActividadAdapter adapter;
    private ListView lvActividades;
    private EditText etNombre;
    private EditText etDescripcion;
    private Spinner spCategoria;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_actividades);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Categorías: 0 Cardio, 1 Fuerza, 2 Flexibilidad, 3 Acuático, 4 Deporte de equipo
        String[] categorias = getResources().getStringArray(R.array.categorias);

        actividades = new ArrayList<>();
        actividades.add(new Actividad(
                getString(R.string.act_yoga_name),
                getString(R.string.act_yoga_desc),
                categorias[2]
        ));
        actividades.add(new Actividad(
                getString(R.string.act_spinning_name),
                getString(R.string.act_spinning_desc),
                categorias[0]
        ));
        actividades.add(new Actividad(
                getString(R.string.act_natacion_name),
                getString(R.string.act_natacion_desc),
                categorias[3]
        ));
        actividades.add(new Actividad(
                getString(R.string.act_crossfit_name),
                getString(R.string.act_crossfit_desc),
                categorias[1]
        ));
        actividades.add(new Actividad(
                getString(R.string.act_futbol_name),
                getString(R.string.act_futbol_desc),
                categorias[4]
        ));

        lvActividades = findViewById(R.id.lvActividades);
        adapter = new ActividadAdapter(this, actividades);
        lvActividades.setAdapter(adapter);

        lvActividades.setOnItemClickListener((parent, view, position, id) -> {
            Actividad actividad = actividades.get(position);
            Toast.makeText(
                    this,
                    getString(R.string.toast_activity_selected, actividad.getNombre()),
                    Toast.LENGTH_SHORT
            ).show();
        });

        // Formulario
        etNombre = findViewById(R.id.etNombre);
        etDescripcion = findViewById(R.id.etDescripcion);
        spCategoria = findViewById(R.id.spCategoria);

        // Desplegable: primera opción = "Selecciona una categoría"
        ArrayList<String> opciones = new ArrayList<>();
        opciones.add(getString(R.string.hint_category));
        opciones.addAll(Arrays.asList(categorias));

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                opciones
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoria.setAdapter(spinnerAdapter);

        Button btnAnadir = findViewById(R.id.btnAnadir);
        btnAnadir.setOnClickListener(v -> anadirActividad());
    }

    private void anadirActividad() {
        String nombre = etNombre.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
        int posicionCategoria = spCategoria.getSelectedItemPosition();

        // Validación: no se da de alta sin todos los datos
        boolean valido = true;
        if (TextUtils.isEmpty(nombre)) {
            etNombre.setError(getString(R.string.error_required));
            valido = false;
        }
        if (TextUtils.isEmpty(descripcion)) {
            etDescripcion.setError(getString(R.string.error_required));
            valido = false;
        }
        if (posicionCategoria == 0) {
            Toast.makeText(this, R.string.error_category, Toast.LENGTH_SHORT).show();
            valido = false;
        }

        if (!valido) {
            return;
        }

        // Alta de la actividad
        String categoria = (String) spCategoria.getSelectedItem();
        actividades.add(new Actividad(nombre, descripcion, categoria));
        adapter.notifyDataSetChanged();
        lvActividades.smoothScrollToPosition(actividades.size() - 1);

        // Limpiar el formulario
        etNombre.setText("");
        etDescripcion.setText("");
        spCategoria.setSelection(0);
        etNombre.requestFocus();

        Toast.makeText(
                this,
                getString(R.string.toast_activity_added, nombre),
                Toast.LENGTH_SHORT
        ).show();
    }
}