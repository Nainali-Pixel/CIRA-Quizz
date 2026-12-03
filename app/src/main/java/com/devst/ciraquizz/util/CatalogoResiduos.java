package com.devst.ciraquizz.util;

import com.devst.ciraquizz.model.Residuo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

// Lista de residuos que reconoce el escáner.
// La "clave" es el texto que lleva cada código QR (por ejemplo "CAJA_CEREAL").
public class CatalogoResiduos {

    private static final Map<String, Residuo> RESIDUOS = new LinkedHashMap<>();

    private static final Random AZAR = new Random();

    static {
        RESIDUOS.put("CAJA_CEREAL", new Residuo("Caja de cereal", Constantes.CARTON, "📦", "Aplánala antes de depositarla."));
        RESIDUOS.put("PAPEL_PERIODICO", new Residuo("Papel periódico", Constantes.CARTON, "📰", "Debe estar seco y limpio."));
        RESIDUOS.put("CAJA_ZAPATOS", new Residuo("Caja de zapatos", Constantes.CARTON, "📦", "Quita el papel de seda y aplánala."));
        RESIDUOS.put("LATA_ALUMINIO", new Residuo("Lata de aluminio", Constantes.ALUMINIO, "🥫", "Vacíala y enjuágala antes de reciclar."));
        RESIDUOS.put("LATA_ATUN", new Residuo("Lata de atún", Constantes.ALUMINIO, "🥫", "Enjuágala para quitar restos de comida."));
        RESIDUOS.put("LATA_REFRESCO", new Residuo("Lata de refresco", Constantes.ALUMINIO, "🥤", "Vacíala y aplástala para ahorrar espacio."));
        RESIDUOS.put("BOTELLA_REFRESCO", new Residuo("Botella de refresco", Constantes.PLASTICO, "🧴", "Vacíala, aplástala y ponle la tapa."));
        RESIDUOS.put("BOLSA_PLASTICO", new Residuo("Bolsa de plástico", Constantes.PLASTICO, "🛍️", "Junta varias bolsas dentro de una."));
        RESIDUOS.put("TAPA_BOTELLA", new Residuo("Tapa de botella", Constantes.PLASTICO, "🔘", "Va al contenedor de plástico."));
        RESIDUOS.put("CASCARA_PLATANO", new Residuo("Cáscara de plátano", Constantes.OTROS, "🍌", "Es orgánico: va al contenedor de otros."));
        RESIDUOS.put("RESTOS_COMIDA", new Residuo("Restos de comida", Constantes.OTROS, "🍎", "Son orgánicos: sirven para compost."));
        RESIDUOS.put("PILA_USADA", new Residuo("Pila usada", Constantes.OTROS, "🔋", "Llévala a un punto limpio, nunca a la basura común."));
        RESIDUOS.put("SERVILLETA_SUCIA", new Residuo("Servilleta sucia", Constantes.OTROS, "🧻", "Con restos de comida no se recicla."));
        RESIDUOS.put("BOTELLA_VIDRIO", new Residuo("Botella de vidrio", Constantes.OTROS, "🍾", "Llévala a la campana de vidrio."));
    }

    // Los 4 QR del proyecto traen solo la categoría (CARTON, ALUMINIO, PLASTICO u OTROS).
    // Aquí elegimos al azar un residuo de esa categoría y devolvemos SU clave (por ejemplo "LATA_ATUN").
    // Si el texto no es una categoría (por ejemplo un QR con una clave de residuo), lo devolvemos igual.
    public static String resolverCodigo(String codigo) {
        if (codigo == null) return null;
        String categoria = codigo.trim().toUpperCase(Locale.ROOT);

        List<String> claves = new ArrayList<>();
        for (Map.Entry<String, Residuo> entrada : RESIDUOS.entrySet()) {
            if (entrada.getValue().getCategoria().equals(categoria)) {
                claves.add(entrada.getKey());
            }
        }
        if (claves.isEmpty()) return codigo;
        return claves.get(AZAR.nextInt(claves.size()));
    }

    // Devuelve el residuo de ese código, o null si no existe
    public static Residuo buscar(String codigo) {
        if (codigo == null) return null;
        return RESIDUOS.get(codigo.trim().toUpperCase(Locale.ROOT));
    }

    // Devuelve todos los residuos del catálogo
    public static List<Residuo> obtenerTodos() {
        return new ArrayList<>(RESIDUOS.values());
    }

    // Convierte la categoría en un texto bonito para mostrar
    public static String nombreContenedor(String categoria) {
        if (categoria == null) return "Otros";
        switch (categoria) {
            case Constantes.CARTON:   return "Cartón";
            case Constantes.ALUMINIO: return "Aluminio / Latas";
            case Constantes.PLASTICO: return "Plástico";
            default:                  return "Otros";
        }
    }
}