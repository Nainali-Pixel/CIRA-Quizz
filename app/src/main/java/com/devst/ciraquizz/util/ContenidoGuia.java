package com.devst.ciraquizz.util;

// Textos de la Guía de reciclaje (qué sí, qué no y consejos de cada categoría).
// Los dejamos aquí juntos para que sea fácil corregirlos o agregar más.
public class ContenidoGuia {

    // Clave especial para abrir la sección de consejos generales
    public static final String CONSEJOS = "CONSEJOS";

    public static String queSiSeRecicla(String categoria) {
        switch (categoria) {
            case Constantes.CARTON:
                return "• Cajas de cereal, de zapatos y de envíos\n• Cartón de huevos\n"
                        + "• Rollos de papel higiénico\n• Diarios, revistas y papel limpio y seco";
            case Constantes.ALUMINIO:
                return "• Latas de bebida\n• Latas de conserva (atún, verduras)\n"
                        + "• Bandejas y papel de aluminio limpios\n• Tapas metálicas";
            case Constantes.PLASTICO:
                return "• Botellas de bebida y de shampoo\n• Bidones y envases de yogur\n"
                        + "• Bolsas limpias\n• Tapas de botellas";
            default:
                return "• Restos de comida y cáscaras (sirven para compost)\n"
                        + "• Vidrio: llévalo a la campana de vidrio\n"
                        + "• Pilas y baterías: llévalas a un punto limpio";
        }
    }

    public static String queNoSeRecicla(String categoria) {
        switch (categoria) {
            case Constantes.CARTON:
                return "• Cartón con grasa o restos de comida (ej. caja de pizza sucia)\n"
                        + "• Cartón mojado o muy sucio\n• Papel plastificado o encerado";
            case Constantes.ALUMINIO:
                return "• Envases con restos de comida\n• Aerosoles que todavía tienen contenido\n"
                        + "• Papel de aluminio muy sucio";
            case Constantes.PLASTICO:
                return "• Plásticos con restos de comida o grasa\n• Envases de químicos peligrosos\n"
                        + "• Pañales";
            default:
                return "• Las pilas y los aparatos electrónicos NO van a la basura común\n"
                        + "• Pañales y servilletas sucias van a la basura";
        }
    }

    public static String consejoClave(String categoria) {
        switch (categoria) {
            case Constantes.CARTON:
                return "Aplánalo para que ocupe menos espacio y mantenlo seco.";
            case Constantes.ALUMINIO:
                return "Vacíalas, enjuágalas y aplástalas antes de depositarlas.";
            case Constantes.PLASTICO:
                return "Enjuágalos, aplástalos y ciérralos con su tapa.";
            default:
                return "Si no sabes dónde va, escanea el QR del contenedor o juega el quiz.";
        }
    }

    // Consejos generales de la sección "Consejos de reciclaje"
    public static String[] consejosGenerales() {
        return new String[]{
                "♻️ Separa tus residuos desde el origen: cada material en su contenedor.",
                "🚿 Enjuaga los envases para quitar restos de comida antes de reciclarlos.",
                "📦 Aplasta cajas, latas y botellas: así ocupan menos espacio.",
                "🍎 No mezcles residuos orgánicos con los reciclables.",
                "🔋 Pilas, baterías y aparatos electrónicos van a un punto limpio.",
                "🛍️ Antes de reciclar, reduce y reutiliza: es la mejor forma de cuidar el planeta.",
                "📱 Si tienes dudas, escanea el QR del contenedor o juega el quiz para practicar."
        };
    }
}