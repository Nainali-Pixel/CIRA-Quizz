package com.devst.ciraquizz;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.devst.ciraquizz.util.CatalogoResiduos;
import com.devst.ciraquizz.util.Constantes;
import com.devst.ciraquizz.util.ContenidoGuia;
import com.devst.ciraquizz.util.TarjetaListaUtil;

// Guía de reciclaje: menú con las categorías de materiales y una sección de consejos.
public class GuiaReciclajeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guia_reciclaje);

        ((TextView) findViewById(R.id.txtTituloAdmin)).setText(R.string.titulo_materiales);
        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());

        LinearLayout contenedor = findViewById(R.id.contenedorGuia);
        agregarCategoria(contenedor, "📦", Constantes.CARTON, "Cajas, papel y cartón");
        agregarCategoria(contenedor, "🥫", Constantes.ALUMINIO, "Latas y envases de metal");
        agregarCategoria(contenedor, "🧴", Constantes.PLASTICO, "Botellas, bidones y bolsas");
        agregarCategoria(contenedor, "🗑️", Constantes.OTROS, "Orgánicos, vidrio, pilas y más");
        agregarCategoria(contenedor, "💡", ContenidoGuia.CONSEJOS, "Buenos hábitos para reciclar mejor");
    }

    private void agregarCategoria(LinearLayout contenedor, String emoji, String clave, String descripcion) {
        String titulo = clave.equals(ContenidoGuia.CONSEJOS)
                ? "Consejos de reciclaje" : CatalogoResiduos.nombreContenedor(clave);

        TarjetaListaUtil.agregarOpcion(this, contenedor, emoji, titulo, descripcion, v -> {
            Intent intent = new Intent(this, GuiaDetalleActivity.class);
            intent.putExtra(GuiaDetalleActivity.EXTRA_CATEGORIA, clave);
            startActivity(intent);
        });
    }
}
