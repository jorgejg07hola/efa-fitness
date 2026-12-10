package com.example.efa_fitness;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UbicacionActivity extends AppCompatActivity {

    private TextView tvUbicacion;
    private Button btnObtenerUbicacion;
    private Button btnVolver;
    private LocationManager locationManager;
    private LocationListener locationListener;

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final ActivityResultLauncher<String[]> requestLocationPermissionsLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fineGranted = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarseGranted = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);

                if (Boolean.TRUE.equals(fineGranted) || Boolean.TRUE.equals(coarseGranted)) {
                    obtenerUbicacion();
                } else {
                    String mensaje = getString(R.string.ubicacion_permiso_denegado);
                    tvUbicacion.setText(mensaje);
                    Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ubicacion);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvUbicacion = findViewById(R.id.tvUbicacion);
        btnObtenerUbicacion = findViewById(R.id.btnObtenerUbicacion);
        btnVolver = findViewById(R.id.btnVolver);
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

        btnObtenerUbicacion.setOnClickListener(v -> verificarPermisosYObtenerUbicacion());
        btnVolver.setOnClickListener(v -> finish());
    }

    private boolean tienePermisoFine() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private boolean tienePermisoCoarse() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void verificarPermisosYObtenerUbicacion() {
        if (tienePermisoFine() || tienePermisoCoarse()) {
            obtenerUbicacion();
        } else {
            requestLocationPermissionsLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void obtenerUbicacion() {
        if (locationManager == null) {
            tvUbicacion.setText(R.string.ubicacion_no_disponible);
            return;
        }

        if (!tienePermisoFine() && !tienePermisoCoarse()) {
            String mensaje = getString(R.string.ubicacion_permiso_denegado);
            tvUbicacion.setText(mensaje);
            Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
            return;
        }

        boolean gpsActivado = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        boolean redActivada = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

        if (!gpsActivado && !redActivada) {
            String mensaje = getString(R.string.ubicacion_gps_desactivado);
            tvUbicacion.setText(mensaje);
            Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
            return;
        }

        tvUbicacion.setText(R.string.ubicacion_solicitando);

        Location mejorUltimaUbicacion = buscarUltimaUbicacionConocida(gpsActivado, redActivada);
        if (mejorUltimaUbicacion != null) {
            mostrarUbicacion(mejorUltimaUbicacion);
        }

        limpiarListenerActual();

        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                mostrarUbicacion(location);
                limpiarListenerActual();
            }

            @Override
            public void onProviderEnabled(@NonNull String provider) {
            }

            @Override
            public void onProviderDisabled(@NonNull String provider) {
            }
        };

        try {
            if (gpsActivado && tienePermisoFine()) {
                locationManager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        1000L,
                        1f,
                        locationListener
                );
            }
            if (redActivada && (tienePermisoFine() || tienePermisoCoarse())) {
                locationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        1000L,
                        1f,
                        locationListener
                );
            }
        } catch (SecurityException e) {
            String mensaje = getString(R.string.ubicacion_permiso_denegado);
            tvUbicacion.setText(mensaje);
            Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
        }
    }

    private Location buscarUltimaUbicacionConocida(boolean gpsActivado, boolean redActivada) {
        Location ubicacionGps = null;
        Location ubicacionRed = null;

        try {
            if (gpsActivado && tienePermisoFine()) {
                ubicacionGps = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            }
            if (redActivada && (tienePermisoFine() || tienePermisoCoarse())) {
                ubicacionRed = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            }
        } catch (SecurityException ignored) {
            return null;
        }

        if (ubicacionGps != null && ubicacionRed != null) {
            return ubicacionGps.getTime() >= ubicacionRed.getTime() ? ubicacionGps : ubicacionRed;
        }
        return ubicacionGps != null ? ubicacionGps : ubicacionRed;
    }

    private void mostrarUbicacion(Location location) {
        double latitud = location.getLatitude();
        double longitud = location.getLongitude();

        executorService.execute(() -> {
            String direccion = obtenerNombreLugar(latitud, longitud);
            String texto;
            if (direccion != null && !direccion.isEmpty()) {
                texto = getString(R.string.ubicacion_formato_con_direccion, latitud, longitud, direccion);
            } else {
                texto = getString(R.string.ubicacion_formato, latitud, longitud);
            }

            mainHandler.post(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    tvUbicacion.setText(texto);
                }
            });
        });
    }

    private String obtenerNombreLugar(double latitud, double longitud) {
        if (!Geocoder.isPresent()) {
            return null;
        }
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> direcciones = geocoder.getFromLocation(latitud, longitud, 1);
            if (direcciones != null && !direcciones.isEmpty()) {
                Address address = direcciones.get(0);
                if (address.getAddressLine(0) != null) {
                    return address.getAddressLine(0);
                }
                return address.getLocality();
            }
        } catch (IOException e) {
            return null;
        }
        return null;
    }

    private void limpiarListenerActual() {
        if (locationManager != null && locationListener != null) {
            locationManager.removeUpdates(locationListener);
            locationListener = null;
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        limpiarListenerActual();
    }

    @Override
    protected void onDestroy() {
        limpiarListenerActual();
        executorService.shutdownNow();
        super.onDestroy();
    }
}