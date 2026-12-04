package com.devst.ciraquizz;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.devst.ciraquizz.model.Residuo;
import com.devst.ciraquizz.util.CatalogoResiduos;
import com.devst.ciraquizz.util.Constantes;
import com.devst.ciraquizz.util.ContenidoGuia;

// Detalle de la Guía de reciclaje: qué sí y qué no se recicla en una categoría,
// o la lista de consejos generales.
public class GuiaDetalleActivity extends AppCompatActivity {

    // Clave del Intent: "CARTON", "ALUMINIO", "PLASTICO", "OTROS" o "CONSEJOS"
    public static final String EXTRA_CATEGORIA = "categoria";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guia_detalle);

        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());

        String categoria = getIntent().getStringExtra(EXTRA_CATEGORIA);
        if (categoria == null) categoria = Constantes.OTROS;

        if (categoria.equals(ContenidoGuia.CONSEJOS)) {
            mostrarConsejos();
        } else {
            mostrarCategoria(categoria);
        }
    }

    private void mostrarCategoria(String categoria) {
        ((TextView) findViewById(R.id.txtTituloAdmin))
                .setText(CatalogoResiduos.nombreContenedor(categoria));

        ((TextView) findViewById(R.id.txtSi)).setText(ContenidoGuia.queSiSeRecicla(categoria));
        ((TextView) findViewById(R.id.txtNo)).setText(ContenidoGuia.queNoSeRecicla(categoria));
        ((TextView) findViewById(R.id.txtConsejoClave)).setText(ContenidoGuia.consejoClave(categoria));

        // Ejemplos: los residuos del catálogo que pertenecen a esta categoría
        StringBuilder ejemplos = new StringBuilder();
        for (Residuo r : CatalogoResiduos.obtenerTodos()) {
            if (r.getCategoria().equals(categoria)) {
                if (ejemplos.length() > 0) ejemplos.append("\n");
                ejemplos.append(r.getEmoji()).append("  ").append(r.getNombre());
            }
        }
        ((TextView) findViewById(R.id.txtEjemplos)).setText(ejemplos.toString());
    }

    private void mostrarConsejos() {
        ((TextView) findViewById(R.id.txtTituloAdmin)).setText(R.string.guia_titulo_consejos);
        findViewById(R.id.bloqueCategoria).setVisibility(View.GONE);

        TextView txtConsejos = findViewById(R.id.txtConsejosGenerales);
        txtConsejos.setVisibility(View.VISIBLE);
        txtConsejos.setText(String.join("\n\n", ContenidoGuia.consejosGenerales()));
    }
}