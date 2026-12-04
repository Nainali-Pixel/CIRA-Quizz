package com.devst.ciraquizz.repositorio;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import com.devst.ciraquizz.model.Pregunta;
import com.devst.ciraquizz.util.AdminGuard;
import com.devst.ciraquizz.util.Constantes;
import com.devst.ciraquizz.util.MensajesError;
import com.devst.ciraquizz.util.PreguntasEjemplo;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;

// Se comunica con Firestore para leer las preguntas del quiz
public class PreguntaRepositorio {

    private static final String TAG = "PreguntaRepositorio";
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    // READ: trae todas las preguntas de la colección "preguntas"
    public void obtenerPreguntas(MutableLiveData<List<Pregunta>> resultado,
                                 MutableLiveData<String> mensaje) {
        db.collection(Constantes.COL_PREGUNTAS)
                .get()
                .addOnSuccessListener(consulta -> {
                    if (consulta.isEmpty()) {
                        // Solo el admin tiene permiso en Firestore para subir las preguntas iniciales.
                        // Si entra otro usuario antes, usamos las de ejemplo en memoria sin dar error.
                        if (AdminGuard.esAdmin(FirebaseAuth.getInstance().getCurrentUser())) {
                            cargarPreguntasEjemplo(resultado, mensaje);
                        } else {
                            resultado.postValue(PreguntasEjemplo.obtener());
                        }
                        return;
                    }
                    List<Pregunta> lista = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : consulta) {
                        try {
                            lista.add(doc.toObject(Pregunta.class));
                        } catch (Exception e) {
                            Log.w(TAG, "Pregunta inválida: " + doc.getId(), e);
                        }
                    }
                    Log.d(TAG, "Preguntas leídas: " + lista.size());
                    resultado.postValue(lista);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error al leer preguntas", e);
                    mensaje.postValue(MensajesError.de(e, "cargar las preguntas"));
                    resultado.postValue(new ArrayList<>());
                });
    }

    // CREATE: sube las preguntas de ejemplo todas juntas (WriteBatch)
    private void cargarPreguntasEjemplo(MutableLiveData<List<Pregunta>> resultado,
                                        MutableLiveData<String> mensaje) {
        WriteBatch lote = db.batch();
        for (Pregunta p : PreguntasEjemplo.obtener()) {
            lote.set(db.collection(Constantes.COL_PREGUNTAS).document(), p);
        }
        lote.commit()
                .addOnSuccessListener(v -> {
                    Log.d(TAG, "Preguntas de ejemplo guardadas");
                    mensaje.postValue("Se cargaron las preguntas iniciales");
                    obtenerPreguntas(resultado, mensaje);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error al guardar ejemplos", e);
                    mensaje.postValue(MensajesError.de(e, "crear las preguntas de ejemplo"));
                    resultado.postValue(PreguntasEjemplo.obtener());
                });
    }
}
