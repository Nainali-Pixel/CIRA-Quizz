package com.devst.ciraquizz;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.devst.ciraquizz.util.Constantes;
import com.devst.ciraquizz.viewmodel.ComentarioViewModel;

// Opinión y sugerencias: se abre desde el menú y desde el resultado del quiz.
// El comentario se guarda en Firestore (colección "comentarios").
public class EnviarComentarioActivity extends AppCompatActivity {

    // Claves de los datos que nos pasan por Intent
    public static final String EXTRA_ORIGEN = "origen";
    public static final String EXTRA_NOMBRE = "nombre";

    private ComentarioViewModel viewModel;
    private EditText edtNombre, edtTexto;
    private Button btnEnviar;
    private TextView txtContador;
    private String origen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enviar_comentario);

        ((TextView) findViewById(R.id.txtTituloAdmin)).setText(R.string.titulo_enviar_comentario);
        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());

        edtNombre = findViewById(R.id.edtNombreComentario);
        edtTexto = findViewById(R.id.edtTextoComentario);
        btnEnviar = findViewById(R.id.btnEnviarComentario);
        txtContador = findViewById(R.id.txtContador);

        // Si venimos del quiz, ya traemos el origen y el nombre escrito
        origen = getIntent().getStringExtra(EXTRA_ORIGEN);
        if (origen == null) origen = Constantes.ORIGEN_MENU;
        String nombre = getIntent().getStringExtra(EXTRA_NOMBRE);
        if (nombre != null) edtNombre.setText(nombre);

        // Contador de caracteres
        edtTexto.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }

            @Override
            public void afterTextChanged(Editable s) {
                txtContador.setText(s.length() + " / 500");
            }
        });

        viewModel = new ViewModelProvider(this).get(ComentarioViewModel.class);

        // Mensajes de validación o de error (ya vienen en español)
        viewModel.getMensaje().observe(this, texto ->
                Toast.makeText(this, texto, Toast.LENGTH_LONG).show());

        viewModel.getEnviado().observe(this, ok -> {
            if (ok) {
                Toast.makeText(this, "¡Gracias por tu opinión!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                // Si falló, dejamos el botón listo para reintentar
                btnEnviar.setEnabled(true);
                btnEnviar.setText(R.string.btn_enviar_comentario);
            }
        });

        btnEnviar.setOnClickListener(v -> {
            boolean enviado = viewModel.enviar(
                    edtNombre.getText().toString(), edtTexto.getText().toString(), origen);
            // Bloqueamos el botón mientras Firebase responde, así no se envía dos veces
            if (enviado) {
                btnEnviar.setEnabled(false);
                btnEnviar.setText(R.string.btn_enviando);
            }
        });
    }
}