package com.devst.ciraquizz;

import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ImageView.ScaleType;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.devst.ciraquizz.model.Pregunta;
import com.devst.ciraquizz.util.AdminGuard;
import com.devst.ciraquizz.util.Constantes;
import com.devst.ciraquizz.util.ImagenUtil;
import com.devst.ciraquizz.viewmodel.AdminViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Pantalla de admin - Agregar o editar pregunta en la colección "preguntas" de Firestore.
public class AgregarPreguntaActivity extends AppCompatActivity {

    public static final String EXTRA_ID_PREGUNTA = "id_pregunta";

    private static final String[] CATEGORIAS = {
            Constantes.CARTON, Constantes.ALUMINIO, Constantes.PLASTICO, Constantes.OTROS
    };

    private AdminViewModel viewModel;
    private EditText etTexto;
    private final EditText[] opciones = new EditText[4];
    private final RadioButton[] radios = new RadioButton[4];
    private final TextView[] chipsCategoria = new TextView[4];
    private TextView chipConImagen, chipSoloTexto, txtInfoImagen;
    private View panelImagen;
    private ImageView imgPrevia;
    private Button btnGuardar;

    private int correcta = 0;
    private String categoriaSeleccionada = Constantes.CARTON;
    private boolean llevaImagen = true;
    private Uri imagenUri = null;

    // Datos existentes cuando se abre en modo edición
    private String idPreguntaEditar = null;
    private String imagenEmojiExistente = "";
    private String imagenBase64Existente = "";
    private String residuoExistente = "";
    private String creadoPorExistente = null;

    private final ActivityResultLauncher<String> selectorImagen =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri == null) return;
                imagenUri = uri;
                mostrarVistaPreviaUri(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_pregunta);
        if (!AdminGuard.validar(this)) return;

        idPreguntaEditar = getIntent().getStringExtra(EXTRA_ID_PREGUNTA);
        boolean modoEdicion = idPreguntaEditar != null && !idPreguntaEditar.trim().isEmpty();

        ((TextView) findViewById(R.id.txtTituloAdmin)).setText(
                modoEdicion ? R.string.titulo_editar_pregunta : R.string.titulo_agregar_pregunta);
        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());

        etTexto           = findViewById(R.id.etTextoPregunta);
        opciones[0]       = findViewById(R.id.etOpcionA);
        opciones[1]       = findViewById(R.id.etOpcionB);
        opciones[2]       = findViewById(R.id.etOpcionC);
        opciones[3]       = findViewById(R.id.etOpcionD);
        radios[0]         = findViewById(R.id.rbOpcionA);
        radios[1]         = findViewById(R.id.rbOpcionB);
        radios[2]         = findViewById(R.id.rbOpcionC);
        radios[3]         = findViewById(R.id.rbOpcionD);
        chipsCategoria[0] = findViewById(R.id.chipCatCarton);
        chipsCategoria[1] = findViewById(R.id.chipCatAluminio);
        chipsCategoria[2] = findViewById(R.id.chipCatPlastico);
        chipsCategoria[3] = findViewById(R.id.chipCatOtros);
        chipConImagen     = findViewById(R.id.chipConImagen);
        chipSoloTexto     = findViewById(R.id.chipSoloTexto);
        txtInfoImagen     = findViewById(R.id.txtInfoImagen);
        panelImagen       = findViewById(R.id.panelImagen);
        imgPrevia         = findViewById(R.id.imgPrevia);
        btnGuardar        = findViewById(R.id.btnGuardar);

        if (modoEdicion) {
            btnGuardar.setText(R.string.btn_guardar_cambios);
        }

        for (int i = 0; i < 4; i++) {
            final int pos = i;
            radios[i].setOnClickListener(v -> marcarCorrecta(pos));
            chipsCategoria[i].setOnClickListener(v -> seleccionarCategoria(CATEGORIAS[pos]));
        }
        marcarCorrecta(0);
        seleccionarCategoria(Constantes.CARTON);

        chipConImagen.setOnClickListener(v -> elegirTipo(true));
        chipSoloTexto.setOnClickListener(v -> elegirTipo(false));
        elegirTipo(true);

        findViewById(R.id.btnElegirImagen).setOnClickListener(v -> selectorImagen.launch("image/*"));
        btnGuardar.setOnClickListener(v -> guardar());

        viewModel = new ViewModelProvider(this).get(AdminViewModel.class);
        viewModel.getMensaje().observe(this, texto -> {
            Toast.makeText(this, texto, Toast.LENGTH_SHORT).show();
            btnGuardar.setEnabled(true);
        });
        viewModel.getGuardado().observe(this, ok -> {
            if (Boolean.TRUE.equals(ok)) {
                Toast.makeText(this, modoEdicion ? "Pregunta actualizada" : "Pregunta guardada",
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });
        viewModel.getPreguntaDetalle().observe(this, this::rellenarParaEditar);

        if (modoEdicion) {
            btnGuardar.setEnabled(false);
            viewModel.cargarPregunta(idPreguntaEditar);
        }
    }

    private void rellenarParaEditar(Pregunta p) {
        btnGuardar.setEnabled(true);
        if (p == null) {
            finish();
            return;
        }
        etTexto.setText(p.getTexto() == null ? "" : p.getTexto());

        if (p.getOpciones() != null) {
            for (int i = 0; i < 4 && i < p.getOpciones().size(); i++) {
                opciones[i].setText(p.getOpciones().get(i));
            }
        }
        int cor = p.getCorrecta();
        marcarCorrecta(cor >= 0 && cor < 4 ? cor : 0);

        String cat = p.getCategoria();
        seleccionarCategoria((cat == null || cat.trim().isEmpty()) ? Constantes.OTROS : cat);

        boolean conImagen = Constantes.TIPO_IMAGEN.equals(p.getTipo()) || p.tieneFoto() || p.tieneImagen();
        elegirTipo(conImagen);

        imagenEmojiExistente = p.getImagen() == null ? "" : p.getImagen();
        imagenBase64Existente = p.getImagenBase64() == null ? "" : p.getImagenBase64();
        residuoExistente = p.getResiduo() == null ? "" : p.getResiduo();
        creadoPorExistente = p.getCreadoPor();

        Bitmap foto = p.tieneFoto() ? ImagenUtil.base64ABitmap(imagenBase64Existente) : null;
        if (foto != null) {
            prepararPreviaFoto();
            imgPrevia.setImageBitmap(foto);
        } else if (!imagenEmojiExistente.isEmpty()) {
            txtInfoImagen.setText(getString(R.string.info_imagen_emoji, imagenEmojiExistente));
        }
    }

    private void mostrarVistaPreviaUri(Uri uri) {
        prepararPreviaFoto();
        imgPrevia.setImageURI(uri);
        txtInfoImagen.setText(R.string.info_imagen_seleccionada);
    }

    private void prepararPreviaFoto() {
        imgPrevia.setPadding(0, 0, 0, 0);
        imgPrevia.setImageTintList(null);
        imgPrevia.setScaleType(ScaleType.CENTER_CROP);
        imgPrevia.setClipToOutline(true);
    }

    private void marcarCorrecta(int posicion) {
        correcta = posicion;
        for (int i = 0; i < 4; i++) radios[i].setChecked(i == posicion);
    }

    private void seleccionarCategoria(String categoria) {
        categoriaSeleccionada = categoria;
        for (int i = 0; i < 4; i++) {
            chipsCategoria[i].setSelected(CATEGORIAS[i].equals(categoria));
        }
    }

    private void elegirTipo(boolean conImagen) {
        llevaImagen = conImagen;
        chipConImagen.setSelected(conImagen);
        chipSoloTexto.setSelected(!conImagen);
        panelImagen.setVisibility(conImagen ? View.VISIBLE : View.GONE);
    }

    private void guardar() {
        String texto = etTexto.getText().toString().trim();
        if (texto.isEmpty()) {
            etTexto.setError("Escribe la pregunta");
            return;
        }

        List<String> listaOpciones = new ArrayList<>();
        for (EditText et : opciones) {
            String opcion = et.getText().toString().trim();
            if (opcion.isEmpty()) {
                et.setError("Escribe la opción");
                return;
            }
            listaOpciones.add(opcion);
        }

        String imagenBase64 = "";
        String emoji = "";
        if (llevaImagen) {
            if (imagenUri != null) {
                try {
                    imagenBase64 = ImagenUtil.uriABase64(this, imagenUri);
                } catch (IOException e) {
                    Toast.makeText(this, "No se pudo leer la imagen", Toast.LENGTH_SHORT).show();
                    return;
                }
            } else if (!imagenBase64Existente.isEmpty()) {
                imagenBase64 = imagenBase64Existente;
            } else if (!imagenEmojiExistente.isEmpty()) {
                emoji = imagenEmojiExistente;
            } else {
                Toast.makeText(this, "Elige la imagen del residuo", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();
        String creadoPor = creadoPorExistente != null && !creadoPorExistente.isEmpty()
                ? creadoPorExistente
                : (usuario != null ? usuario.getUid() : "admin");

        String residuo = residuoExistente != null && !residuoExistente.isEmpty() ? residuoExistente : texto;
        Pregunta pregunta = new Pregunta(texto, listaOpciones, correcta,
                llevaImagen ? Constantes.TIPO_IMAGEN : Constantes.TIPO_TEORICA,
                categoriaSeleccionada, emoji, residuo, creadoPor);
        pregunta.setImagenBase64(imagenBase64);
        if (idPreguntaEditar != null && !idPreguntaEditar.trim().isEmpty()) {
            pregunta.setId(idPreguntaEditar);
        }

        btnGuardar.setEnabled(false);
        viewModel.guardarPregunta(pregunta);
    }
}
