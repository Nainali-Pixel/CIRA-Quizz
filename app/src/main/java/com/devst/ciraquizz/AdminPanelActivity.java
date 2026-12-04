package com.devst.ciraquizz;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.devst.ciraquizz.util.AdminGuard;
import com.devst.ciraquizz.util.TarjetaListaUtil;

// Panel de administración: reúne las pantallas exclusivas de la cuenta admin.
public class AdminPanelActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!AdminGuard.validar(this)) return;
        setContentView(R.layout.activity_admin_panel);

        ((TextView) findViewById(R.id.txtTituloAdmin)).setText(R.string.titulo_panel_admin);
        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());

        LinearLayout contenedor = findViewById(R.id.contenedorOpciones);
        agregarDestino(contenedor, "💬", getString(R.string.titulo_comentarios),
                getString(R.string.desc_admin_comentarios), ComentariosActivity.class);
        agregarDestino(contenedor, "👥", getString(R.string.titulo_participantes),
                getString(R.string.desc_admin_participantes), ParticipantesActivity.class);
        agregarDestino(contenedor, "📝", getString(R.string.titulo_admin_preguntas),
                getString(R.string.desc_admin_preguntas), AdminPreguntasActivity.class);
        agregarDestino(contenedor, "➕", getString(R.string.titulo_agregar_pregunta),
                getString(R.string.desc_agregar_pregunta), AgregarPreguntaActivity.class);
        agregarDestino(contenedor, "📍", "Ubicación y sedes",
                "Sedes de Santo Tomás en MySQL y distancias desde tu ubicación", MapaSedesActivity.class);
    }

    private void agregarDestino(LinearLayout contenedor, String emoji, String titulo,
                                String descripcion, Class<?> destino) {
        TarjetaListaUtil.agregarOpcion(this, contenedor, emoji, titulo, descripcion,
                v -> startActivity(new Intent(this, destino)));
    }
}
