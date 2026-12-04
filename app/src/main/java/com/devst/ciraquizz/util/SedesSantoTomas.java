package com.devst.ciraquizz.util;

import com.devst.ciraquizz.model.Sede;

import java.util.ArrayList;
import java.util.List;

// Copia local de las sedes. La usamos solo si MySQL no responde, para que el mapa
// siga funcionando durante una demostración. Deben coincidir con los datos de schema.sql.
public class SedesSantoTomas {

    public static List<Sede> obtener() {
        List<Sede> lista = new ArrayList<>();
        lista.add(new Sede(0, "Santo Tomás Santiago Centro", "Santiago",
                "Barrio Universitario, cerca de Metro Los Héroes", -33.4525, -70.6617));
        lista.add(new Sede(0, "Santo Tomás Providencia", "Providencia",
                "Sector Manuel Montt", -33.4311, -70.6176));
        lista.add(new Sede(0, "Santo Tomás San Joaquín", "San Joaquín",
                "Av. Vicuña Mackenna 4835", -33.4970, -70.6170));
        lista.add(new Sede(0, "Santo Tomás Puente Alto", "Puente Alto",
                "Av. Troncal San Francisco 0331", -33.5990, -70.5740));
        return lista;
    }
}
