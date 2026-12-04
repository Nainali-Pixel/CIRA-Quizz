/**
 * Repositorio para guardar comentarios de usuarios en Firestore (colección "comentarios").
 */
package com.devst.ciraquizz.repositorio;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;

import com.devst.ciraquizz.model.Comentario;
import com.devst.ciraquizz.util.Constantes;
import com.google.firebase.firestore.FirebaseFirestore;
import com.devst.ciraquizz.util.MensajesError;

// Guarda en Firestore (colección "comentarios") las opiniones de los usuarios
public class ComentarioRepositorio {

    private static final String TAG = "ComentarioRepositorio";
    private final FirebaseFirestore bd = FirebaseFirestore.getInstance();

    // FIREBASE (escritura): agrega un documento nuevo a "comentarios".
    // La fecha la pone el servidor (@ServerTimestamp en el modelo Comentario).
    public void guardar(Comentario comentario,
                        MutableLiveData<Boolean> enviado,
                        MutableLiveData<String> mensaje) {
        bd.collection(Constantes.COL_COMENTARIOS)
                .add(comentario)
                .addOnSuccessListener(ref -> enviado.postValue(true))
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error al guardar comentario", e);

                    enviado.postValue(false);
                    mensaje.postValue(MensajesError.de(e, "enviar tu comentario"));
                });
    }
}