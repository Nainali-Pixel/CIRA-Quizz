package com.devst.ciraquizz.util;

import com.devst.ciraquizz.BuildConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Abre la conexión a MySQL Server. Los datos (host, puerto, base, usuario y clave) NO están
// escritos aquí: se editan en local.properties y llegan por BuildConfig.
// IMPORTANTE: siempre se debe llamar desde un hilo secundario (nunca desde el hilo principal).
public class ConexionMySql {

    // connectTimeout y socketTimeout evitan que la app quede esperando indefinidamente.
    // allowPublicKeyRetrieval=true permite autenticar con caching_sha2_password sin SSL en pruebas locales.
    private static final String URL = "jdbc:mysql://" + BuildConfig.MYSQL_HOST + ":"
            + BuildConfig.MYSQL_PUERTO + "/" + BuildConfig.MYSQL_BD
            + "?useSSL=false&allowPublicKeyRetrieval=true&useUnicode=true"
            + "&characterEncoding=UTF-8&serverTimezone=UTC"
            + "&connectTimeout=5000&socketTimeout=8000";

    public static Connection abrir() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el controlador de MySQL Server", e);
        }
        return DriverManager.getConnection(URL, BuildConfig.MYSQL_USUARIO, BuildConfig.MYSQL_CLAVE);
    }
}
