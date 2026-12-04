package com.devst.ciraquizz.repositorio;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import com.devst.ciraquizz.model.Puntaje;
import com.devst.ciraquizz.util.Constantes;
import com.devst.ciraquizz.util.MensajesError;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

// Se comunica con Firestore para guardar y leer puntajes
public class PuntajeRepositorio {

    private static final String TAG = "PuntajeRepositorio";
    private static final int LIMITE_HISTORIAL = 50;
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    // CREATE: guarda un puntaje nuevo (Firestore genera el ID con add)
    public void guardarPuntaje(Puntaje puntaje,
                               MutableLiveData<Boolean> guardado,
                               MutableLiveData<String> mensaje) {
        db.collection(Constantes.COL_PUNTAJES)
                .add(puntaje)
                .addOnSuccessListener(ref -> {
                    Log.d(TAG, "Puntaje guardado con ID: " + ref.getId());
                    mensaje.postValue("Puntaje guardado en el historial");
                    guardado.postValue(true);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error al guardar puntaje", e);
                    mensaje.postValue(MensajesError.de(e, "guardar tu puntaje"));
                    guardado.postValue(false);
                });
    }

    // READ: los mejores puntajes, de mayor a menor
    public void obtenerMejores(int cantidad,
                               MutableLiveData<List<Puntaje>> resultado,
                               MutableLiveData<String> mensaje) {
        db.collection(Constantes.COL_PUNTAJES)
                .orderBy("puntaje", Query.Direction.DESCENDING)
                .limit(cantidad)
                .get()
                .addOnSuccessListener(consulta -> resultado.postValue(mapearPuntajes(consulta)))
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error al leer puntajes", e);
                    mensaje.postValue(MensajesError.de(e, "cargar el ranking"));
                });
    }

    // READ: últimos puntajes ordenados por fecha (más recientes primero)
    public void obtenerHistorial(MutableLiveData<List<Puntaje>> resultado,
                                 MutableLiveData<String> mensaje) {
        db.collection(Constantes.COL_PUNTAJES)
                .orderBy("fecha", Query.Direction.DESCENDING)
                .limit(LIMITE_HISTORIAL)
                .get()
                .addOnSuccessListener(consulta -> resultado.postValue(mapearPuntajes(consulta)))
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error al leer historial", e);
                    mensaje.postValue(MensajesError.de(e, "cargar el historial"));
                    resultado.postValue(new ArrayList<>());
                });
    }

    private List<Puntaje> mapearPuntajes(QuerySnapshot consulta) {
        List<Puntaje> lista = new ArrayList<>();
        for (QueryDocumentSnapshot doc : consulta) {
            try {
                lista.add(doc.toObject(Puntaje.class));
            } catch (Exception e) {
                Log.w(TAG, "Documento de puntaje inválido: " + doc.getId(), e);
            }
        }
        return lista;
    }
}
