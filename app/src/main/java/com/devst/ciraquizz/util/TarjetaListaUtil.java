package com.devst.ciraquizz.util;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.devst.ciraquizz.R;
import com.devst.ciraquizz.model.Puntaje;

import java.util.List;

// Utilidad compartida para dibujar tarjetas de opciones y filas de puntajes sin repetir código.
public class TarjetaListaUtil {

    // Agrega una tarjeta con emoji, título y descripción usando item_tarjeta_opcion.xml
    public static void agregarOpcion(Context contexto, LinearLayout contenedor,
                                     String emoji, String titulo, String descripcion,
                                     View.OnClickListener alTocar) {
        View tarjeta = LayoutInflater.from(contexto)
                .inflate(R.layout.item_tarjeta_opcion, contenedor, false);
        ((TextView) tarjeta.findViewById(R.id.txtEmoji)).setText(emoji);
        ((TextView) tarjeta.findViewById(R.id.txtTituloOpcion)).setText(titulo);
        ((TextView) tarjeta.findViewById(R.id.txtDescripcionOpcion)).setText(descripcion);
        tarjeta.setOnClickListener(alTocar);
        contenedor.addView(tarjeta);
    }

    // Dibuja filas de puntajes usando item_puntaje.xml (reutilizado en Resultado e Historial)
    public static void mostrarPuntajes(Context contexto, LinearLayout contenedor,
                                       TextView txtVacio, List<Puntaje> lista,
                                       boolean mostrarFechaYTotal) {
        contenedor.removeAllViews();
        if (lista == null || lista.isEmpty()) {
            txtVacio.setVisibility(View.VISIBLE);
            return;
        }
        txtVacio.setVisibility(View.GONE);

        LayoutInflater inflater = LayoutInflater.from(contexto);
        for (int i = 0; i < lista.size(); i++) {
            Puntaje p = lista.get(i);
            View fila = inflater.inflate(R.layout.item_puntaje, contenedor, false);

            TextView txtPosicion = fila.findViewById(R.id.txtPosicion);
            txtPosicion.setText(String.valueOf(i + 1));
            if (i == 0) {
                txtPosicion.setBackgroundTintList(
                        ContextCompat.getColorStateList(contexto, R.color.cira_amarillo));
            }

            String nombre = p.getNombre() == null ? "Anónimo" : p.getNombre();
            if (mostrarFechaYTotal && p.getFecha() != null) {
                nombre = nombre + "  ·  " + FechaUtil.formatear(p.getFecha());
            }
            ((TextView) fila.findViewById(R.id.txtNombre)).setText(nombre);

            String puntos = mostrarFechaYTotal
                    ? p.getPuntaje() + " / " + p.getTotal()
                    : String.valueOf(p.getPuntaje());
            ((TextView) fila.findViewById(R.id.txtPuntos)).setText(puntos);

            contenedor.addView(fila);
        }
    }
}
