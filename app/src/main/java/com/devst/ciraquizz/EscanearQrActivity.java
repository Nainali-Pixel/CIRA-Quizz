package com.devst.ciraquizz;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.devst.ciraquizz.model.Residuo;
import com.devst.ciraquizz.util.CatalogoResiduos;
import com.devst.ciraquizz.util.Constantes;
import com.google.zxing.client.android.Intents;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

// Pantalla 2 - Escanear QR:
// 1) Lee el código del contenedor y elige un residuo de esa categoría.
// 2) Muestra solo la imagen del residuo; oculta la categoría y el consejo.
// 3) El usuario elige qué categoría cree que es.
// 4) Indica si acertó o no, muestra la información completa y ofrece ir al Quiz.
public class EscanearQrActivity extends AppCompatActivity {

    private static final String KEY_ULTIMO_CODIGO = "ultimo_codigo";
    private static final String KEY_CATEGORIA_ELEGIDA = "categoria_elegida";

    private static final String[] CATEGORIAS = {
            Constantes.CARTON, Constantes.ALUMINIO, Constantes.PLASTICO, Constantes.OTROS
    };
    private static final int[] ETIQUETAS_RES = {
            R.string.cat_carton_chip, R.string.cat_aluminio_chip,
            R.string.cat_plastico_chip, R.string.cat_otros_chip
    };
    private static final int[] COLORES_BASE = {
            R.color.cira_verde, R.color.cira_azul, R.color.cira_amarillo, R.color.cira_gris
    };

    private View zonaEscaneo, hojaResultado, bloquePreguntaQr, bloqueInformacion;
    private TextView txtEmoji, txtEstadoImagen, txtAyudaPregunta, txtResultadoRespuesta;
    private TextView txtNombreResiduo, txtContenedor, txtConsejo, txtInstruccion;
    private Button btnContinuarQuiz;
    private final Button[] botonesOpcion = new Button[4];

    private String ultimoCodigo;
    private String categoriaElegida;

    // Abre la cámara de la librería zxing y recibe el texto del QR
    private final ActivityResultLauncher<ScanOptions> lanzadorEscaner =
            registerForActivityResult(new ScanContract(), resultado -> {
                if (resultado.getContents() == null) {
                    Intent original = resultado.getOriginalIntent();
                    if (original != null && original.hasExtra(Intents.Scan.MISSING_CAMERA_PERMISSION)) {
                        txtInstruccion.setText(R.string.qr_permiso_camara);
                    } else {
                        txtInstruccion.setText(R.string.qr_cancelado);
                    }
                    if (ultimoCodigo == null) {
                        zonaEscaneo.setVisibility(View.VISIBLE);
                        hojaResultado.setVisibility(View.GONE);
                    }
                } else {
                    ultimoCodigo = CatalogoResiduos.resolverCodigo(resultado.getContents());
                    categoriaElegida = null;
                    mostrarResiduo(ultimoCodigo);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_escanear_qr);

        zonaEscaneo           = findViewById(R.id.zonaEscaneo);
        hojaResultado         = findViewById(R.id.hojaResultado);
        bloquePreguntaQr      = findViewById(R.id.bloquePreguntaQr);
        bloqueInformacion     = findViewById(R.id.bloqueInformacion);
        txtEmoji              = findViewById(R.id.txtEmoji);
        txtEstadoImagen       = findViewById(R.id.txtEstadoImagen);
        txtAyudaPregunta      = findViewById(R.id.txtAyudaPregunta);
        txtResultadoRespuesta = findViewById(R.id.txtResultadoRespuesta);
        txtNombreResiduo      = findViewById(R.id.txtNombreResiduo);
        txtContenedor         = findViewById(R.id.txtContenedor);
        txtConsejo            = findViewById(R.id.txtConsejo);
        txtInstruccion        = findViewById(R.id.txtInstruccion);
        btnContinuarQuiz      = findViewById(R.id.btnContinuarQuiz);
        Button btnEscanearOtro = findViewById(R.id.btnEscanearOtro);

        botonesOpcion[0] = findViewById(R.id.btnQrCarton);
        botonesOpcion[1] = findViewById(R.id.btnQrAluminio);
        botonesOpcion[2] = findViewById(R.id.btnQrPlastico);
        botonesOpcion[3] = findViewById(R.id.btnQrOtros);

        for (int i = 0; i < 4; i++) {
            final int indice = i;
            botonesOpcion[i].setOnClickListener(v -> responderCategoria(CATEGORIAS[indice]));
        }

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());
        zonaEscaneo.setOnClickListener(v -> abrirEscaner());
        btnEscanearOtro.setOnClickListener(v -> abrirEscaner());
        btnContinuarQuiz.setOnClickListener(v -> {
            startActivity(new Intent(this, QuizActivity.class));
            finish();
        });

        if (savedInstanceState != null) {
            ultimoCodigo = savedInstanceState.getString(KEY_ULTIMO_CODIGO);
            categoriaElegida = savedInstanceState.getString(KEY_CATEGORIA_ELEGIDA);
        }

        if (ultimoCodigo != null) {
            mostrarResiduo(ultimoCodigo);
        } else if (savedInstanceState == null) {
            abrirEscaner();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (ultimoCodigo != null) {
            outState.putString(KEY_ULTIMO_CODIGO, ultimoCodigo);
        }
        if (categoriaElegida != null) {
            outState.putString(KEY_CATEGORIA_ELEGIDA, categoriaElegida);
        }
    }

    private void abrirEscaner() {
        ScanOptions opciones = new ScanOptions();
        opciones.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
        opciones.setPrompt("Enfoca el código QR del contenedor");
        opciones.setBeepEnabled(true);
        opciones.setOrientationLocked(false);
        lanzadorEscaner.launch(opciones);
    }

    private void mostrarResiduo(String codigo) {
        Residuo residuo = CatalogoResiduos.buscar(codigo);
        zonaEscaneo.setVisibility(View.GONE);
        hojaResultado.setVisibility(View.VISIBLE);

        if (residuo == null) {
            txtEmoji.setText("❓");
            txtEstadoImagen.setText(R.string.qr_no_reconocido);
            bloquePreguntaQr.setVisibility(View.GONE);
            txtResultadoRespuesta.setVisibility(View.GONE);
            bloqueInformacion.setVisibility(View.VISIBLE);
            txtNombreResiduo.setText(R.string.qr_codigo_no_reconocido);
            txtContenedor.setVisibility(View.GONE);
            txtConsejo.setText(R.string.qr_no_pertenece);
            btnContinuarQuiz.setVisibility(View.GONE);
            return;
        }

        txtEmoji.setText(residuo.getEmoji());
        txtEstadoImagen.setText(R.string.qr_observa_residuo);
        bloquePreguntaQr.setVisibility(View.VISIBLE);
        txtContenedor.setVisibility(View.VISIBLE);

        if (categoriaElegida == null) {
            restaurarOpciones();
            txtAyudaPregunta.setVisibility(View.VISIBLE);
            txtResultadoRespuesta.setVisibility(View.GONE);
            bloqueInformacion.setVisibility(View.GONE);
            btnContinuarQuiz.setVisibility(View.GONE);
        } else {
            mostrarResultadoRespuesta(residuo, categoriaElegida);
        }
    }

    private void responderCategoria(String elegida) {
        if (categoriaElegida != null) return;
        Residuo residuo = CatalogoResiduos.buscar(ultimoCodigo);
        if (residuo == null) return;

        categoriaElegida = elegida;
        mostrarResultadoRespuesta(residuo, elegida);
    }

    private void restaurarOpciones() {
        for (int i = 0; i < 4; i++) {
            botonesOpcion[i].setText(ETIQUETAS_RES[i]);
            botonesOpcion[i].setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(this, COLORES_BASE[i])));
            botonesOpcion[i].setTextColor(ContextCompat.getColor(this,
                    i == 2 ? R.color.cira_texto : R.color.white));
            botonesOpcion[i].setAlpha(1f);
            botonesOpcion[i].setEnabled(true);
        }
    }

    private void mostrarResultadoRespuesta(Residuo residuo, String elegida) {
        String correcta = residuo.getCategoria();
        boolean acierto = correcta.equals(elegida);

        for (int i = 0; i < 4; i++) {
            botonesOpcion[i].setEnabled(false);
            String cat = CATEGORIAS[i];
            String etiqueta = getString(ETIQUETAS_RES[i]);
            if (cat.equals(correcta)) {
                botonesOpcion[i].setText(getString(R.string.qr_opcion_correcta_formato, etiqueta));
                botonesOpcion[i].setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(this, R.color.cira_verde)));
                botonesOpcion[i].setTextColor(ContextCompat.getColor(this, R.color.white));
                botonesOpcion[i].setAlpha(1f);
            } else if (cat.equals(elegida)) {
                botonesOpcion[i].setText(getString(R.string.qr_opcion_incorrecta_formato, etiqueta));
                botonesOpcion[i].setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(this, R.color.cira_rojo)));
                botonesOpcion[i].setTextColor(ContextCompat.getColor(this, R.color.white));
                botonesOpcion[i].setAlpha(1f);
            } else {
                botonesOpcion[i].setText(etiqueta);
                botonesOpcion[i].setAlpha(0.4f);
            }
        }

        txtAyudaPregunta.setVisibility(View.GONE);
        txtResultadoRespuesta.setVisibility(View.VISIBLE);
        if (acierto) {
            txtResultadoRespuesta.setText(R.string.qr_respuesta_correcta);
            txtResultadoRespuesta.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.cira_verde_claro)));
            txtResultadoRespuesta.setTextColor(ContextCompat.getColor(this, R.color.cira_verde_oscuro));
        } else {
            txtResultadoRespuesta.setText(getString(R.string.qr_respuesta_incorrecta,
                    CatalogoResiduos.nombreContenedor(correcta)));
            txtResultadoRespuesta.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(this, R.color.cira_rojo_claro)));
            txtResultadoRespuesta.setTextColor(ContextCompat.getColor(this, R.color.cira_rojo));
        }

        bloqueInformacion.setVisibility(View.VISIBLE);
        txtNombreResiduo.setText(residuo.getNombre());
        txtContenedor.setText(getString(R.string.qr_categoria_formato,
                CatalogoResiduos.nombreContenedor(correcta)));
        txtConsejo.setText(getString(R.string.qr_consejo_formato, residuo.getConsejo()));

        btnContinuarQuiz.setVisibility(View.VISIBLE);
    }
}
