package com.devst.ciraquizz.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.devst.ciraquizz.model.Puntaje;
import com.devst.ciraquizz.repositorio.PuntajeRepositorio;

import java.util.List;

// Guarda la lista del historial para que no se pierda al girar la pantalla
public class HistorialViewModel extends ViewModel {

    private final PuntajeRepositorio repositorio = new PuntajeRepositorio();
    private final MutableLiveData<List<Puntaje>> historial = new MutableLiveData<>();
    private final MutableLiveData<String> mensaje = new MutableLiveData<>();

    public LiveData<List<Puntaje>> getHistorial() { return historial; }
    public LiveData<String> getMensaje() { return mensaje; }

    // Pide los puntajes guardados en Firestore (colección "puntajes")
    public void cargar() {
        repositorio.obtenerHistorial(historial, mensaje);
    }
}