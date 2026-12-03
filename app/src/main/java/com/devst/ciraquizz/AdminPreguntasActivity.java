package com.devst.ciraquizz;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.devst.ciraquizz.adaptador.PreguntaAdminAdapter;
import com.devst.ciraquizz.model.Pregunta;
import com.devst.ciraquizz.util.AdminGuard;
import com.devst.ciraquizz.util.Constantes;
import com.devst.ciraquizz.viewmodel.AdminViewModel;

import java.util.ArrayList;

// Pantalla de admin - Administrar preguntas: busca, filtra por tipo/categoría, edita y elimina.
public class AdminPreguntasActivity extends AppCompatActivity {

    private AdminViewModel viewModel;
    private PreguntaAdminAdapter adapter;
    private ProgressBar cargando;
    private TextView txtVacio;

    private TextView chipTipoTodos, chipTipoImagen, chipTipoTeorica;
    private TextView chipCatTodas, chipCatCarton, chipCatAluminio, chipCatPlastico, chipCatOtros;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_preguntas);
        if (!AdminGuard.validar(this)) return;

        ((TextView) findViewById(R.id.txtTituloAdmin)).setText(R.string.titulo_admin_preguntas);
        findViewById(R.id.btnAtras).setOnClickListener(v -> finish());
        findViewById(R.id.btnAgregarPregunta).setOnClickListener(v ->
                startActivity(new Intent(this, AgregarPreguntaActivity.class)));

        cargando        = findViewById(R.id.cargando);
        txtVacio        = findViewById(R.id.txtVacio);
        chipTipoTodos   = findViewById(R.id.chipTipoTodos);
        chipTipoImagen  = findViewById(R.id.chipTipoImagen);
        chipTipoTeorica = findViewById(R.id.chipTipoTeorica);
        chipCatTodas    = findViewById(R.id.chipFiltroCatTodas);
        chipCatCarton   = findViewById(R.id.chipFiltroCatCarton);
        chipCatAluminio = findViewById(R.id.chipFiltroCatAluminio);
        chipCatPlastico = findViewById(R.id.chipFiltroCatPlastico);
        chipCatOtros    = findViewById(R.id.chipFiltroCatOtros);

        adapter = new PreguntaAdminAdapter(this::abrirEditar, this::mostrarDialogoEliminar);
        RecyclerView lista = findViewById(R.id.listaPreguntas);
        lista.setLayoutManager(new LinearLayoutManager(this));
        lista.setAdapter(adapter);

        // Buscador de texto
        EditText etBuscar = findViewById(R.id.etBuscar);
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                adapter.filtrarTexto(s.toString());
                actualizarVacio();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Chips de filtro por tipo
        chipTipoTodos.setOnClickListener(v -> seleccionarTipo(null));
        chipTipoImagen.setOnClickListener(v -> seleccionarTipo(Constantes.TIPO_IMAGEN));
        chipTipoTeorica.setOnClickListener(v -> seleccionarTipo(Constantes.TIPO_TEORICA));

        // Chips de filtro por categoría
        chipCatTodas.setOnClickListener(v -> seleccionarCategoria(null));
        chipCatCarton.setOnClickListener(v -> seleccionarCategoria(Constantes.CARTON));
        chipCatAluminio.setOnClickListener(v -> seleccionarCategoria(Constantes.ALUMINIO));
        chipCatPlastico.setOnClickListener(v -> seleccionarCategoria(Constantes.PLASTICO));
        chipCatOtros.setOnClickListener(v -> seleccionarCategoria(Constantes.OTROS));

        seleccionarTipo(null);
        seleccionarCategoria(null);

        viewModel = new ViewModelProvider(this).get(AdminViewModel.class);
        viewModel.getMensaje().observe(this, texto ->
                Toast.makeText(this, texto, Toast.LENGTH_SHORT).show());
        viewModel.getPreguntas().observe(this, preguntas -> {
            cargando.setVisibility(View.GONE);
            adapter.actualizar(preguntas == null ? new ArrayList<>() : preguntas);
            adapter.filtrarTexto(etBuscar.getText().toString());
            actualizarVacio();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) viewModel.cargarPreguntas();
    }

    private void seleccionarTipo(String tipo) {
        chipTipoTodos.setSelected(tipo == null);
        chipTipoImagen.setSelected(Constantes.TIPO_IMAGEN.equals(tipo));
        chipTipoTeorica.setSelected(Constantes.TIPO_TEORICA.equals(tipo));
        adapter.filtrarTipo(tipo);
        actualizarVacio();
    }

    private void seleccionarCategoria(String categoria) {
        chipCatTodas.setSelected(categoria == null);
        chipCatCarton.setSelected(Constantes.CARTON.equals(categoria));
        chipCatAluminio.setSelected(Constantes.ALUMINIO.equals(categoria));
        chipCatPlastico.setSelected(Constantes.PLASTICO.equals(categoria));
        chipCatOtros.setSelected(Constantes.OTROS.equals(categoria));
        adapter.filtrarCategoria(categoria);
        actualizarVacio();
    }

    private void actualizarVacio() {
        txtVacio.setVisibility(adapter.estaVacia() && cargando.getVisibility() == View.GONE
                ? View.VISIBLE : View.GONE);
    }

    private void abrirEditar(Pregunta pregunta) {
        if (pregunta.getId() == null || pregunta.getId().trim().isEmpty()) {
            Toast.makeText(this, "No se pudo identificar la pregunta", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, AgregarPreguntaActivity.class);
        intent.putExtra(AgregarPreguntaActivity.EXTRA_ID_PREGUNTA, pregunta.getId());
        startActivity(intent);
    }

    private void mostrarDialogoEliminar(Pregunta pregunta) {
        View vista = getLayoutInflater().inflate(R.layout.dialog_eliminar_pregunta, null);
        ((TextView) vista.findViewById(R.id.txtPreguntaEliminar))
                .setText(PreguntaAdminAdapter.textoVisible(pregunta));

        AlertDialog dialogo = new AlertDialog.Builder(this).setView(vista).create();
        if (dialogo.getWindow() != null) {
            dialogo.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        vista.findViewById(R.id.btnCancelar).setOnClickListener(v -> dialogo.dismiss());
        vista.findViewById(R.id.btnConfirmarEliminar).setOnClickListener(v -> {
            viewModel.eliminarPregunta(pregunta.getId());
            dialogo.dismiss();
        });
        dialogo.show();
    }
}
