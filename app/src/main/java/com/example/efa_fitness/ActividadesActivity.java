package com.example.efa_fitness;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class ActividadesActivity extends AppCompatActivity {

    private ArrayList<Actividad> actividades;
    private ActividadAdapter adapter;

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

        ListView lvActividades = findViewById(R.id.lvActividades);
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
    }
}