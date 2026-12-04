package com.devst.ciraquizz.adaptador;

import android.location.Location;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.devst.ciraquizz.R;
import com.devst.ciraquizz.model.Sede;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Dibuja la lista de sedes. Si ya tenemos la ubicación del admin, muestra la distancia a cada sede.
public class SedeAdapter extends RecyclerView.Adapter<SedeAdapter.Fila> {

    // La Activity decide qué hacer al tocar (o mantener presionada) una sede
    public interface AlTocar {
        void tocar(Sede sede);
        void mantener(Sede sede);
    }

    private List<Sede> lista = new ArrayList<>();
    private final AlTocar oyente;
    private Location miUbicacion; // null hasta que se obtenga

    public SedeAdapter(AlTocar oyente) {
        this.oyente = oyente;
    }

    public void actualizar(List<Sede> nuevaLista) {
        this.lista = nuevaLista;
        notifyDataSetChanged();
    }

    public void setUbicacion(Location ubicacion) {
        this.miUbicacion = ubicacion;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Fila onCreateViewHolder(@NonNull ViewGroup padre, int tipo) {
        View vista = LayoutInflater.from(padre.getContext()).inflate(R.layout.item_sede, padre, false);
        return new Fila(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull Fila fila, int posicion) {
        Sede sede = lista.get(posicion);
        fila.txtNombre.setText(sede.getNombre());
        fila.txtDireccion.setText(sede.getComuna() + " · " + sede.getDireccion());

        if (miUbicacion == null) {
            fila.txtDistancia.setText("Toca para verla en el mapa");
        } else {
            float[] resultado = new float[1];
            Location.distanceBetween(miUbicacion.getLatitude(), miUbicacion.getLongitude(),
                    sede.getLatitud(), sede.getLongitud(), resultado);
            fila.txtDistancia.setText(textoDistancia(resultado[0]));
        }

        fila.itemView.setOnClickListener(v -> oyente.tocar(sede));
        fila.itemView.setOnLongClickListener(v -> {
            oyente.mantener(sede);
            return true;
        });
    }

    // Convierte metros en un texto: "850 m" o "3,2 km"
    public static String textoDistancia(float metros) {
        if (metros < 1000) {
            return "A " + Math.round(metros) + " m de ti";
        }
        return String.format(Locale.getDefault(), "A %.1f km de ti", metros / 1000f);
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class Fila extends RecyclerView.ViewHolder {
        final TextView txtNombre, txtDireccion, txtDistancia;

        Fila(@NonNull View itemView) {
            super(itemView);
            txtNombre = itemView.findViewById(R.id.txtNombreSede);
            txtDireccion = itemView.findViewById(R.id.txtDireccionSede);
            txtDistancia = itemView.findViewById(R.id.txtDistanciaSede);
        }
    }
}
