package com.devst.ciraquizz.util;

import android.app.Activity;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

// Protege las pantallas de administración: solo entra quien tenga un UID de la lista
// Constantes.UIDS_ADMIN. El menú también la usa para mostrar u ocultar la opción "Administración".
public class AdminGuard {

    // true si el usuario es la cuenta admin (sirve para mostrar u ocultar botones)
    public static boolean esAdmin(FirebaseUser usuario) {
        return usuario != null && Constantes.UIDS_ADMIN.contains(usuario.getUid());
    }

    // Devuelve true si el usuario puede entrar. Si devuelve false, la Activity ya se cerró:
    // hay que salir del onCreate de inmediato (return).
    public static boolean validar(Activity actividad) {
        if (!Constantes.EXIGIR_SESION_ADMIN) return true;

        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();

        if (usuario == null) {
            Toast.makeText(actividad, "Debes iniciar sesión para entrar aquí.", Toast.LENGTH_SHORT).show();
            actividad.finish();
            return false;
        }

        if (!esAdmin(usuario)) {
            Toast.makeText(actividad, "Esta sección es solo para la cuenta administradora.", Toast.LENGTH_SHORT).show();
            actividad.finish();
            return false;
        }

        return true;
    }
}