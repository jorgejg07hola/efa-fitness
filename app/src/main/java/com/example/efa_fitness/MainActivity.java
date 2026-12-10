package com.example.efa_fitness;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        // Iconos de la barra de estado en blanco (el fondo es oscuro)
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button btnActividades = findViewById(R.id.btnActividades);
        Button btnUbicacion = findViewById(R.id.btnUbicacion);
        Button btnAcercaDe = findViewById(R.id.btnAcercaDe);

        btnActividades.setOnClickListener(v ->
                startActivity(new Intent(this, ActividadesActivity.class)));

        btnUbicacion.setOnClickListener(v ->
                startActivity(new Intent(this, UbicacionActivity.class)));

        btnAcercaDe.setOnClickListener(v ->
                startActivity(new Intent(this, AcercaDeActivity.class)));
    }
}