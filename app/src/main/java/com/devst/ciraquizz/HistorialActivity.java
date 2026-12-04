package com.devst.ciraquizz;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.devst.ciraquizz.util.TarjetaListaUtil;
import com.devst.ciraquizz.viewmodel.HistorialViewModel;

// Pantalla Historial: muestra los puntajes guardados en Firestore (colección "puntajes")
// y permite abrir "Mis registros de reciclaje".
public class HistorialActivity extends AppCompatActivity {

    private HistorialViewModel viewModel;
    private LinearLayout listaHistorial;
    private TextView txtSinHistorial;
    private ProgressBar cargando;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        ((TextView) findViewById(R.id.txtTituloAdmin)).setText(R.string.titulo_historial);
        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());
        findViewById(R.id.btnMisRegistros).setOnClickListener(v ->
                startActivity(new Intent(this, RegistrosActivity.class)));

        listaHistorial = findViewById(R.id.listaHistorial);
        txtSinHistorial = findViewById(R.id.txtSinHistorial);
        cargando = findViewById(R.id.cargando);

        viewModel = new ViewModelProvider(this).get(HistorialViewModel.class);

        viewModel.getHistorial().observe(this, lista -> {
            cargando.setVisibility(View.GONE);
            TarjetaListaUtil.mostrarPuntajes(this, listaHistorial, txtSinHistorial, lista, true);
        });

        viewModel.getMensaje().observe(this, texto -> {
            cargando.setVisibility(View.GONE);
            Toast.makeText(this, texto, Toast.LENGTH_LONG).show();
        });

        viewModel.cargar();
    }
}
