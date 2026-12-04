package com.devst.ciraquizz.repositorio;

import android.util.Log;

import com.devst.ciraquizz.util.AdminGuard;
import com.devst.ciraquizz.util.Constantes;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

// Guarda y actualiza los datos básicos del usuario en Firestore (colección "usuarios").
public class UsuarioRepositorio {

    private static final String TAG = "UsuarioRepositorio";
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public void registrarIngreso(FirebaseUser usuario) {
        if (usuario == null) return;

        Map<String, Object> datos = new HashMap<>();
        datos.put("uid", usuario.getUid());
        datos.put("correo", usuario.getEmail() != null ? usuario.getEmail() : "");
        datos.put("rol", AdminGuard.esAdmin(usuario) ? "admin" : "usuario");
        datos.put("ultimoIngreso", FieldValue.serverTimestamp());

        db.collection(Constantes.COL_USUARIOS)
                .document(usuario.getUid())
                .set(datos, SetOptions.merge())
                .addOnFailureListener(e -> Log.w(TAG, "No se pudo guardar el perfil del usuario", e));
    }
}
