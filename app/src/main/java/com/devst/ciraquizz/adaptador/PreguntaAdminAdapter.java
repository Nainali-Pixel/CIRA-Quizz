package com.devst.ciraquizz.adaptador;

import android.annotation.SuppressLint;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.devst.ciraquizz.R;
import com.devst.ciraquizz.model.Pregunta;
import com.devst.ciraquizz.util.CatalogoResiduos;
import com.devst.ciraquizz.util.Constantes;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Dibuja la lista de "Administrar preguntas" (item_pregunta_admin.xml) y filtra por texto, tipo y categoría.
public class PreguntaAdminAdapter extends RecyclerView.Adapter<PreguntaAdminAdapter.Fila> {

    public interface AlEditar { void editar(Pregunta pregunta); }
    public interface AlEliminar { void eliminar(Pregunta pregunta); }

    private final List<Pregunta> todas = new ArrayList<>();
    private final List<Pregunta> visibles = new ArrayList<>();
    private final AlEditar alEditar;
    private final AlEliminar alEliminar;

    private String busqueda = "";
    private String filtroTipo = null;       // null = todos, TIPO_IMAGEN, TIPO_TEORICA
    private String filtroCategoria = null;  // null = todas, CARTON, ALUMINIO, PLASTICO, OTROS

    public PreguntaAdminAdapter(AlEditar alEditar, AlEliminar alEliminar) {
        this.alEditar = alEditar;
        this.alEliminar = alEliminar;
    }

    public void actualizar(List<Pregunta> nueva) {
        todas.clear();
        todas.addAll(nueva);
        aplicarFiltros();
    }

    public void filtrarTexto(String texto) {
        busqueda = texto == null ? "" : texto.trim().toLowerCase(Locale.getDefault());
        aplicarFiltros();
    }

    public void filtrarTipo(String tipo) {
        filtroTipo = tipo;
        aplicarFiltros();
    }

    public void filtrarCategoria(String categoria) {
        filtroCategoria = categoria;
        aplicarFiltros();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void aplicarFiltros() {
        visibles.clear();
        Locale locale = Locale.getDefault();
        for (Pregunta p : todas) {
            if (filtroTipo != null && !filtroTipo.equals(p.getTipo())) continue;
            if (filtroCategoria != null && !filtroCategoria.equals(p.getCategoria())) continue;

            if (busqueda.isEmpty() || textoVisible(p).toLowerCase(locale).contains(busqueda)) {
                visibles.add(p);
            }
        }
        notifyDataSetChanged();
    }

    // Agrega el nombre del residuo si la pregunta de imagen usa el enunciado genérico
    public static String textoVisible(Pregunta p) {
        String texto = p.getTexto() == null ? "" : p.getTexto();
        String residuo = p.getResiduo();
        if (Constantes.TIPO_IMAGEN.equals(p.getTipo()) && residuo != null
                && !residuo.isEmpty() && !texto.contains(residuo)) {
            return texto + " (" + residuo + ")";
        }
        return texto;
    }

    public boolean estaVacia() { return visibles.isEmpty(); }

    @NonNull
    @Override
    public Fila onCreateViewHolder(@NonNull ViewGroup padre, int tipo) {
        View vista = LayoutInflater.from(padre.getContext())
                .inflate(R.layout.item_pregunta_admin, padre, false);
        return new Fila(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull Fila fila, int posicion) {
        Pregunta p = visibles.get(posicion);
        boolean conImagen = Constantes.TIPO_IMAGEN.equals(p.getTipo());

        fila.txtTexto.setText(textoVisible(p));
        fila.txtTipo.setText(conImagen ? "Con imagen" : "Teórica");
        fila.txtTipo.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(
                fila.itemView.getContext(),
                conImagen ? R.color.cira_azul_claro : R.color.cira_verde_claro)));
        fila.txtTipo.setTextColor(ContextCompat.getColor(fila.itemView.getContext(),
                conImagen ? R.color.cira_azul : R.color.cira_verde_oscuro));

        String cat = p.getCategoria();
        fila.txtCategoria.setText((cat == null || cat.trim().isEmpty())
                ? "Sin categoría" : CatalogoResiduos.nombreContenedor(cat));

        fila.itemView.setOnClickListener(v -> alEditar.editar(p));
        fila.btnEliminar.setOnClickListener(v -> alEliminar.eliminar(p));
    }

    @Override
    public int getItemCount() { return visibles.size(); }

    public static class Fila extends RecyclerView.ViewHolder {
        final TextView txtTipo, txtCategoria, txtTexto;
        final View btnEliminar;

        Fila(@NonNull View vista) {
            super(vista);
            txtTipo      = vista.findViewById(R.id.txtTipo);
            txtCategoria = vista.findViewById(R.id.txtCategoria);
            txtTexto     = vista.findViewById(R.id.txtTexto);
            btnEliminar  = vista.findViewById(R.id.btnEliminar);
        }
    }
}
