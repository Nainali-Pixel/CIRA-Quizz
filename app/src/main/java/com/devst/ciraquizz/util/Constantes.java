package com.devst.ciraquizz.util;

import java.util.Collections;
import java.util.Set;

// Nombres que usa toda la app (categorías de reciclaje y colecciones de Firestore)
public class Constantes {

    // Categorías de reciclaje
    public static final String CARTON = "CARTON";
    public static final String ALUMINIO = "ALUMINIO";
    public static final String PLASTICO = "PLASTICO";
    public static final String OTROS = "OTROS";

    // Colecciones de Firestore
    public static final String COL_PREGUNTAS   = "preguntas";
    public static final String COL_PUNTAJES    = "puntajes";
    public static final String COL_COMENTARIOS = "comentarios";
    public static final String COL_USUARIOS    = "usuarios";

    // Tipos de pregunta
    public static final String TIPO_IMAGEN  = "IMAGEN";
    public static final String TIPO_TEORICA = "TEORICA";
    
    // Desde dónde se escribió un comentario
    public static final String ORIGEN_QUIZ = "QUIZ";
    public static final String ORIGEN_MENU = "MENU";

    // ── Control de administradores ──────────────────────────────────────────────
    public static final boolean EXIGIR_SESION_ADMIN = true;

    // UIDs de Firebase Auth que tienen acceso admin.
    public static final Set<String> UIDS_ADMIN =
            Collections.singleton("N2JFyZBpWCOfKAJf9t1SRkYSJ313");
}
