package com.devst.ciraquizz;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.devst.ciraquizz.model.RegistroReciclaje;
import com.devst.ciraquizz.util.CatalogoResiduos;
import com.devst.ciraquizz.util.Constantes;
import com.devst.ciraquizz.util.MensajesError;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

// Pantalla de registros personales de reciclaje (CRUD privado en Firestore por ownerUid)
public class RegistrosActivity extends AppCompatActivity {

    private static final String COLECCION = "registros_reciclaje";
    private static final String[] CATEGORIAS = {
            CatalogoResiduos.nombreContenedor(Constantes.CARTON),
            CatalogoResiduos.nombreContenedor(Constantes.ALUMINIO),
            CatalogoResiduos.nombreContenedor(Constantes.PLASTICO),
            CatalogoResiduos.nombreContenedor(Constantes.OTROS)
    };

    private FirebaseFirestore db;
    private String uid;
    private LinearLayout listaRegistros;
    private TextView txtSinRegistros;
    private ListenerRegistration listener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) {
            Toast.makeText(this, "Debes iniciar sesión para ver tus registros", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        db = FirebaseFirestore.getInstance();

        setContentView(R.layout.activity_registros);
        ((TextView) findViewById(R.id.txtTituloAdmin)).setText(R.string.titulo_mis_registros);
        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());

        listaRegistros = findViewById(R.id.listaRegistros);
        txtSinRegistros = findViewById(R.id.txtSinRegistros);
        findViewById(R.id.btnAgregarRegistro).setOnClickListener(v -> abrirFormulario(null));
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (db == null || uid == null) return;
        listener = db.collection(COLECCION).whereEqualTo("ownerUid", uid)
                .addSnapshotListener((snap, error) -> {
                    if (error != null) {
                        aviso(MensajesError.de(error, "consultar tus registros"));
                        return;
                    }
                    listaRegistros.removeAllViews();
                    if (snap == null || snap.isEmpty()) {
                        txtSinRegistros.setVisibility(View.VISIBLE);
                        return;
                    }
                    txtSinRegistros.setVisibility(View.GONE);
                    List<RegistroReciclaje> registros = new ArrayList<>();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        RegistroReciclaje r = doc.toObject(RegistroReciclaje.class);
                        if (r != null) {
                            r.setId(doc.getId());
                            registros.add(r);
                        }
                    }
                    registros.sort((a, b) -> Long.compare(b.getActualizado(), a.getActualizado()));
                    LayoutInflater inflater = LayoutInflater.from(this);
                    for (RegistroReciclaje r : registros) {
                        agregarTarjeta(inflater, r);
                    }
                });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (listener != null) {
            listener.remove();
            listener = null;
        }
    }

    private void agregarTarjeta(LayoutInflater inflater, RegistroReciclaje r) {
        View tarjeta = inflater.inflate(R.layout.item_registro, listaRegistros, false);

        ((TextView) tarjeta.findViewById(R.id.txtNombreRegistro))
                .setText(getString(R.string.registro_titulo_formato, emojiCategoria(r.getCategoria()), r.getNombre()));
        ((TextView) tarjeta.findViewById(R.id.txtCategoriaCantidad))
                .setText(getString(R.string.registro_categoria_cantidad, r.getCategoria(), r.getCantidad()));

        TextView txtDetalle = tarjeta.findViewById(R.id.txtDetalleRegistro);
        if (r.getDetalle() != null && !r.getDetalle().trim().isEmpty()) {
            txtDetalle.setText(getString(R.string.registro_detalle_formato, r.getDetalle()));
            txtDetalle.setVisibility(View.VISIBLE);
        }

        tarjeta.findViewById(R.id.btnEditarRegistro).setOnClickListener(v -> abrirFormulario(r));
        tarjeta.findViewById(R.id.btnEliminarRegistro).setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Eliminar registro")
                .setMessage("¿Deseas eliminar \"" + r.getNombre() + "\"?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Eliminar", (a, b) -> eliminar(r))
                .show());

        listaRegistros.addView(tarjeta);
    }

    private String emojiCategoria(String categoria) {
        if (categoria == null) return "♻️";
        if (categoria.startsWith("Cartón")) return "📦";
        if (categoria.startsWith("Aluminio")) return "🥫";
        if (categoria.startsWith("Plástico")) return "🧴";
        if (categoria.startsWith("Vidrio")) return "🍾";
        return "♻️";
    }

    private void abrirFormulario(RegistroReciclaje actual) {
        float dp = getResources().getDisplayMetrics().density;
        int pad = Math.round(20 * dp);

        LinearLayout contenedor = new LinearLayout(this);
        contenedor.setPadding(pad, Math.round(12 * dp), pad, 0);
        contenedor.setOrientation(LinearLayout.VERTICAL);

        EditText edtNombre = crearCampo("Nombre del residuo (ej. Botella)", contenedor);
        TextView lblCat = new TextView(this);
        lblCat.setText(R.string.registro_label_categoria);
        lblCat.setTextSize(13);
        lblCat.setTextColor(ContextCompat.getColor(this, R.color.cira_texto_suave));
        lblCat.setPadding(0, Math.round(10 * dp), 0, Math.round(4 * dp));
        contenedor.addView(lblCat);

        Spinner spCategoria = new Spinner(this);
        spCategoria.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, CATEGORIAS));
        contenedor.addView(spCategoria);

        EditText edtCantidad = crearCampo("Cantidad (número entero)", contenedor);
        edtCantidad.setInputType(InputType.TYPE_CLASS_NUMBER);
        EditText edtDetalle = crearCampo("Detalle u observación (opcional)", contenedor);

        if (actual != null) {
            edtNombre.setText(actual.getNombre());
            edtCantidad.setText(String.valueOf(actual.getCantidad()));
            edtDetalle.setText(actual.getDetalle());
            for (int i = 0; i < CATEGORIAS.length; i++) {
                if (CATEGORIAS[i].equals(actual.getCategoria())) {
                    spCategoria.setSelection(i);
                    break;
                }
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(actual == null ? "Nuevo registro" : "Editar registro")
                .setView(contenedor)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Guardar", null)
                .create();

        dialog.setOnShowListener(x -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nombre = edtNombre.getText().toString().trim();
            String cantTexto = edtCantidad.getText().toString().trim();
            if (nombre.isEmpty()) {
                edtNombre.setError("Campo obligatorio");
                return;
            }
            long cantVal;
            try {
                cantVal = Long.parseLong(cantTexto);
            } catch (NumberFormatException e) {
                edtCantidad.setError("Ingresa un número entero válido");
                return;
            }
            if (cantVal <= 0) {
                edtCantidad.setError("Ingresa una cantidad mayor que cero");
                return;
            }
            RegistroReciclaje nuevo = new RegistroReciclaje(
                    nombre,
                    spCategoria.getSelectedItem().toString(),
                    cantVal,
                    edtDetalle.getText().toString().trim(),
                    uid,
                    System.currentTimeMillis());
            guardar(nuevo, actual, dialog);
        }));
        dialog.show();
    }

    private EditText crearCampo(String hint, LinearLayout contenedor) {
        float dp = getResources().getDisplayMetrics().density;
        EditText campo = new EditText(this);
        campo.setHint(hint);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Math.round(8 * dp);
        contenedor.addView(campo, lp);
        return campo;
    }

    private void guardar(RegistroReciclaje r, RegistroReciclaje anterior, AlertDialog dialog) {
        DocumentReference ref;
        if (anterior == null) {
            ref = db.collection(COLECCION).document();
        } else {
            if (anterior.getId() == null || anterior.getId().trim().isEmpty()) {
                aviso("No se pudo identificar el registro a actualizar");
                return;
            }
            ref = db.collection(COLECCION).document(anterior.getId());
        }
        ref.set(r.toMap())
                .addOnSuccessListener(v -> {
                    dialog.dismiss();
                    aviso(anterior == null ? "Registro creado" : "Registro actualizado");
                })
                .addOnFailureListener(e -> aviso(MensajesError.de(e, "guardar el registro")));
    }

    private void eliminar(RegistroReciclaje r) {
        if (r.getId() == null || r.getId().trim().isEmpty()) {
            aviso("No se pudo identificar el registro a eliminar");
            return;
        }
        db.collection(COLECCION).document(r.getId()).delete()
                .addOnSuccessListener(v -> aviso("Registro eliminado"))
                .addOnFailureListener(e -> aviso(MensajesError.de(e, "eliminar el registro")));
    }

    private void aviso(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }
}
