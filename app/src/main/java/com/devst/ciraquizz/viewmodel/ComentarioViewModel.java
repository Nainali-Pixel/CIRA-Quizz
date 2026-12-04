package com.devst.ciraquizz.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.devst.ciraquizz.model.Comentario;
import com.devst.ciraquizz.repositorio.ComentarioRepositorio;

// Valida el comentario y lo manda a guardar
public class ComentarioViewModel extends ViewModel {

    private final ComentarioRepositorio repositorio = new ComentarioRepositorio();
    private final MutableLiveData<Boolean> enviado = new MutableLiveData<>(false);
    private final MutableLiveData<String> mensaje = new MutableLiveData<>();

    public LiveData<Boolean> getEnviado() { return enviado; }
    public LiveData<String> getMensaje() { return mensaje; }

    // Devuelve true si pasó las validaciones y se envió (así la pantalla bloquea el botón)
    public boolean enviar(String nombre, String texto, String origen) {
        String nombreLimpio = nombre == null ? "" : nombre.trim();
        String textoLimpio = texto == null ? "" : texto.trim();

        // Validaciones del formulario
        if (textoLimpio.isEmpty()) {
            mensaje.setValue("Escribe tu comentario antes de enviarlo");
            return false;
        }
        if (textoLimpio.length() < 5) {
            mensaje.setValue("Tu comentario es muy corto. Escribe al menos 5 caracteres");
            return false;
        }
        if (textoLimpio.length() > 500) {
            mensaje.setValue("Tu comentario es muy largo. El máximo es de 500 caracteres");
            return false;
        }
        if (nombreLimpio.length() > 20) {
            mensaje.setValue("El nombre debe tener máximo 20 letras");
            return false;
        }

        repositorio.guardar(new Comentario(nombreLimpio, textoLimpio, origen), enviado, mensaje);
        return true;
    }
}