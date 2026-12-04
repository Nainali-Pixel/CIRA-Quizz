package com.devst.ciraquizz.repositorio;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.devst.ciraquizz.model.Sede;
import com.devst.ciraquizz.util.ConexionMySql;
import com.devst.ciraquizz.util.MensajesError;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Consultas a MySQL Server exclusivamente para las sedes (solo accesible por la cuenta admin).
// Se ejecuta en un hilo secundario para no bloquear la interfaz de usuario.
public class SedeRepositorio {

    private static final String TAG = "SedeRepositorio";

    private final ExecutorService hilo = Executors.newSingleThreadExecutor();
    private final Handler principal = new Handler(Looper.getMainLooper());

    public interface AlLeer<T> {
        void exito(T datos);
        void error(String mensaje);
    }

    // Lee las sedes activas desde MySQL Server
    public void obtenerSedes(AlLeer<List<Sede>> oyente) {
        hilo.execute(() -> {
            String sql = "SELECT id, nombre, comuna, direccion, latitud, longitud "
                    + "FROM sedes WHERE activa = TRUE ORDER BY nombre";

            try (Connection conexion = ConexionMySql.abrir();
                 PreparedStatement consulta = conexion.prepareStatement(sql);
                 ResultSet filas = consulta.executeQuery()) {

                List<Sede> lista = new ArrayList<>();
                while (filas.next()) {
                    lista.add(new Sede(
                            filas.getInt("id"),
                            filas.getString("nombre"),
                            filas.getString("comuna"),
                            filas.getString("direccion"),
                            filas.getDouble("latitud"),
                            filas.getDouble("longitud")));
                }
                principal.post(() -> oyente.exito(lista));

            } catch (SQLException e) {
                Log.w(TAG, "Error al leer sedes desde MySQL", e);
                String mensaje = MensajesError.deMySql(e);
                principal.post(() -> oyente.error(mensaje));
            }
        });
    }

    // Se llama en onDestroy de la pantalla para cerrar el hilo secundario
    public void cerrar() {
        hilo.shutdown();
    }
}
