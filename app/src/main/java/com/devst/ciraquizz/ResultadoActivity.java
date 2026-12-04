package com.devst.ciraquizz;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;
import androidx.lifecycle.ViewModelProvider;

import com.devst.ciraquizz.util.Constantes;
import com.devst.ciraquizz.util.TarjetaListaUtil;
import com.devst.ciraquizz.viewmodel.ResultadoViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Pantalla 4 - Quiz finalizado: muestra el puntaje y lo guarda en Firestore
public class ResultadoActivity extends AppCompatActivity {

    // Claves para recibir los datos desde QuizActivity
    public static final String EXTRA_ACIERTOS = "aciertos";
    public static final String EXTRA_TOTAL = "total";
    public static final String EXTRA_RESPUESTAS = "respuestas";

    private ResultadoViewModel viewModel;
    private EditText edtNombre;
    private Button btnGuardar;
    private LinearLayout listaMejores;
    private TextView txtSinPuntajes;

    private int aciertos, total;
    private List<Map<String, Object>> respuestas = new ArrayList<>();

    @Override
    @SuppressWarnings("unchecked")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resultado);

        // Datos que vienen del Quiz
        aciertos = getIntent().getIntExtra(EXTRA_ACIERTOS, 0);
        total = getIntent().getIntExtra(EXTRA_TOTAL, 10);
        ArrayList<HashMap<String, Object>> recibidas =
                IntentCompat.getSerializableExtra(getIntent(), EXTRA_RESPUESTAS, ArrayList.class);
        if (recibidas != null) respuestas = new ArrayList<>(recibidas);

        TextView txtPuntaje = findViewById(R.id.txtPuntaje);
        edtNombre      = findViewById(R.id.edtNombre);
        btnGuardar     = findViewById(R.id.btnGuardar);
        listaMejores   = findViewById(R.id.listaMejores);
        txtSinPuntajes = findViewById(R.id.txtSinPuntajes);

        txtPuntaje.setText(getString(R.string.formato_puntaje, aciertos, total));

        viewModel = new ViewModelProvider(this).get(ResultadoViewModel.class);

        // Observadores (MVVM)
        viewModel.getMensaje().observe(this, texto ->
                Toast.makeText(this, texto, Toast.LENGTH_SHORT).show());

        viewModel.getGuardado().observe(this, ok -> {
            if (ok) {
                btnGuardar.setEnabled(false);
                btnGuardar.setText(R.string.btn_puntaje_guardado);
                edtNombre.setEnabled(false);
                viewModel.cargarMejores();
            } else {
                btnGuardar.setEnabled(true);
            }
        });

        viewModel.getMejores().observe(this, lista ->
                TarjetaListaUtil.mostrarPuntajes(this, listaMejores, txtSinPuntajes, lista, false));

        // Botones
        btnGuardar.setOnClickListener(v -> {
            boolean enviado = viewModel.guardarPuntaje(
                    edtNombre.getText().toString(), aciertos, total, respuestas);
            if (enviado) btnGuardar.setEnabled(false);
        });

        findViewById(R.id.btnReintentar).setOnClickListener(v -> {
            startActivity(new Intent(this, QuizActivity.class));
            finish();
        });

        findViewById(R.id.btnVolverMenu).setOnClickListener(v -> finish());

        findViewById(R.id.btnComentario).setOnClickListener(v -> {
            Intent intent = new Intent(this, EnviarComentarioActivity.class);
            intent.putExtra(EnviarComentarioActivity.EXTRA_ORIGEN, Constantes.ORIGEN_QUIZ);
            intent.putExtra(EnviarComentarioActivity.EXTRA_NOMBRE, edtNombre.getText().toString().trim());
            startActivity(intent);
        });

        viewModel.cargarMejores();
    }
}
