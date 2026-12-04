package com.devst.ciraquizz;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.devst.ciraquizz.adaptador.SedeAdapter;
import com.devst.ciraquizz.model.Sede;
import com.devst.ciraquizz.repositorio.SedeRepositorio;
import com.devst.ciraquizz.util.AdminGuard;
import com.devst.ciraquizz.util.SedesSantoTomas;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Pantalla del admin (Alternativa sin API Key):
// 1) Obtiene la ubicación del dispositivo mediante GPS.
// 2) Muestra una lista de sedes (desde MySQL o local).
// 3) Al tocar una sede, abre la aplicación de Google Maps externa para ver la dirección.
public class MapaSedesActivity extends AppCompatActivity {

    private final SedeRepositorio repositorio = new SedeRepositorio();
    private FusedLocationProviderClient clienteUbicacion;
    private CancellationTokenSource cancelacion;
    private SedeAdapter adaptador;

    private List<Sede> sedes = new ArrayList<>();
    private Location miUbicacion;

    private TextView txtCoordenadas, txtSedeCercana, txtEstadoSedes;
    private Button btnMiUbicacion;

    private final ActivityResultLauncher<String[]> pedirPermiso = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(), resultado -> {
                boolean concedido = Boolean.TRUE.equals(resultado.get(Manifest.permission.ACCESS_FINE_LOCATION))
                        || Boolean.TRUE.equals(resultado.get(Manifest.permission.ACCESS_COARSE_LOCATION));
                if (concedido) {
                    obtenerMiUbicacion();
                } else if (!shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)) {
                    mostrarDialogoAjustes();
                } else {
                    Toast.makeText(this, "Sin el permiso de ubicación no podemos calcular distancias.", Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!AdminGuard.validar(this)) return;
        setContentView(R.layout.activity_mapa_sedes);

        ((TextView) findViewById(R.id.txtTituloAdmin)).setText("Sedes y Direcciones");
        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());

        txtCoordenadas = findViewById(R.id.txtCoordenadas);
        txtSedeCercana = findViewById(R.id.txtSedeCercana);
        txtEstadoSedes = findViewById(R.id.txtEstadoSedes);
        btnMiUbicacion = findViewById(R.id.btnMiUbicacion);

        clienteUbicacion = LocationServices.getFusedLocationProviderClient(this);

        RecyclerView lista = findViewById(R.id.listaSedes);
        lista.setLayoutManager(new LinearLayoutManager(this));
        adaptador = new SedeAdapter(new SedeAdapter.AlTocar() {
            @Override
            public void tocar(Sede sede) {
                // Alternativa 1: Abrir mapa externo al tocar
                abrirNavegacion(sede);
            }

            @Override
            public void mantener(Sede sede) {
                abrirNavegacion(sede);
            }
        });
        lista.setAdapter(adaptador);

        btnMiUbicacion.setOnClickListener(v -> obtenerMiUbicacion());

        cargarSedes();
    }

    private void cargarSedes() {
        repositorio.obtenerSedes(new SedeRepositorio.AlLeer<List<Sede>>() {
            @Override
            public void exito(List<Sede> datos) {
                if (isFinishing() || isDestroyed()) return;
                sedes = datos;
                txtEstadoSedes.setText("Sedes cargadas desde MySQL: " + datos.size());
                adaptador.actualizar(sedes);
            }

            @Override
            public void error(String mensaje) {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(MapaSedesActivity.this, mensaje, Toast.LENGTH_LONG).show();
                sedes = SedesSantoTomas.obtener();
                txtEstadoSedes.setText("Sin conexión a MySQL: cargando lista local.");
                adaptador.actualizar(sedes);
            }
        });
    }

    private void obtenerMiUbicacion() {
        if (!tienePermisoUbicacion()) {
            pedirPermiso.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION});
            return;
        }
        if (!gpsActivado()) {
            mostrarDialogoGps();
            return;
        }
        pedirUbicacionActual();
    }

    private boolean tienePermisoUbicacion() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private boolean gpsActivado() {
        LocationManager administrador = getSystemService(LocationManager.class);
        return administrador != null && administrador.isLocationEnabled();
    }

    @SuppressLint("MissingPermission")
    private void pedirUbicacionActual() {
        btnMiUbicacion.setEnabled(false);
        txtCoordenadas.setText("Buscando tu ubicación…");

        if (cancelacion != null) cancelacion.cancel();
        cancelacion = new CancellationTokenSource();

        clienteUbicacion.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancelacion.getToken())
                .addOnSuccessListener(ubicacion -> {
                    if (isFinishing() || isDestroyed()) return;
                    btnMiUbicacion.setEnabled(true);
                    if (ubicacion != null) {
                        alObtenerUbicacion(ubicacion);
                    } else {
                        txtCoordenadas.setText("Ubicación no disponible");
                    }
                })
                .addOnFailureListener(e -> {
                    if (isFinishing() || isDestroyed()) return;
                    btnMiUbicacion.setEnabled(true);
                    txtCoordenadas.setText("Error al obtener ubicación");
                });
    }

    private void alObtenerUbicacion(Location ubicacion) {
        miUbicacion = ubicacion;
        txtCoordenadas.setText(String.format(Locale.getDefault(),
                "Tu ubicación: %.4f, %.4f",
                ubicacion.getLatitude(), ubicacion.getLongitude()));

        adaptador.setUbicacion(ubicacion);

        Sede cercana = buscarSedeMasCercana();
        if (cercana != null) {
            float[] distancia = new float[1];
            Location.distanceBetween(ubicacion.getLatitude(), ubicacion.getLongitude(),
                    cercana.getLatitud(), cercana.getLongitud(), distancia);
            txtSedeCercana.setText("Sede más cercana: " + cercana.getNombre());
        }
    }

    private Sede buscarSedeMasCercana() {
        Sede masCercana = null;
        float menor = Float.MAX_VALUE;
        float[] resultado = new float[1];
        for (Sede sede : sedes) {
            Location.distanceBetween(miUbicacion.getLatitude(), miUbicacion.getLongitude(),
                    sede.getLatitud(), sede.getLongitud(), resultado);
            if (resultado[0] < menor) {
                menor = resultado[0];
                masCercana = sede;
            }
        }
        return masCercana;
    }

    private void mostrarDialogoGps() {
        new AlertDialog.Builder(this)
                .setTitle("GPS desactivado")
                .setMessage("Activa el GPS para calcular la distancia a las sedes.")
                .setPositiveButton("Activar", (d, w) ->
                        startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)))
                .setNegativeButton("Cerrar", null)
                .show();
    }

    private void mostrarDialogoAjustes() {
        new AlertDialog.Builder(this)
                .setTitle("Permiso denegado")
                .setMessage("Activa el permiso de ubicación en los ajustes para ver distancias.")
                .setPositiveButton("Ajustes", (d, w) -> {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    intent.setData(Uri.fromParts("package", getPackageName(), null));
                    startActivity(intent);
                })
                .setNegativeButton("Cerrar", null)
                .show();
    }

    private void abrirNavegacion(Sede sede) {
        // Abre la app de Google Maps externa con la ubicación de la sede
        Uri destino = Uri.parse("geo:" + sede.getLatitud() + "," + sede.getLongitud()
                + "?q=" + sede.getLatitud() + "," + sede.getLongitud()
                + "(" + Uri.encode(sede.getNombre()) + ")");
        Intent intent = new Intent(Intent.ACTION_VIEW, destino);
        intent.setPackage("com.google.android.apps.maps"); // Forzamos Google Maps si existe
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, destino)); // Si no, cualquier app de mapas
            } catch (ActivityNotFoundException e2) {
                Toast.makeText(this, "No tienes una aplicación de mapas instalada.", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cancelacion != null) cancelacion.cancel();
        repositorio.cerrar();
    }
}
