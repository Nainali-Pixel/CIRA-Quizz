package com.devst.ciraquizz.util;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.firestore.FirebaseFirestoreException;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.sql.SQLException;

// Convierte los errores técnicos (casi siempre en inglés) en mensajes claros en español.
// Así el usuario nunca ve textos como "PERMISSION_DENIED" o "Communications link failure".
public class MensajesError {

    // Mensaje completo para mostrar. Ejemplo: de(e, "cargar las preguntas")
    // -> "No pudimos cargar las preguntas. Revisa tu conexión a internet e inténtalo de nuevo."
    public static String de(Throwable error, String accion) {
        return "No pudimos " + accion + ". " + causa(error);
    }

    // Solo la causa, para Firebase y red en general
    public static String causa(Throwable error) {
        if (error instanceof FirebaseNetworkException || error instanceof UnknownHostException
                || error instanceof SocketTimeoutException || error instanceof ConnectException) {
            return "Revisa tu conexión a internet e inténtalo de nuevo.";
        }
        if (error instanceof FirebaseTooManyRequestsException) {
            return "Hiciste demasiados intentos seguidos. Espera unos minutos y vuelve a probar.";
        }
        if (error instanceof FirebaseFirestoreException) {
            switch (((FirebaseFirestoreException) error).getCode()) {
                case PERMISSION_DENIED:
                    return "Tu cuenta no tiene permiso para hacer esto.";
                case UNAUTHENTICATED:
                    return "Tu sesión expiró. Cierra sesión e ingresa de nuevo.";
                case UNAVAILABLE:
                case DEADLINE_EXCEEDED:
                    return "El servidor no responde por ahora. Inténtalo en unos minutos.";
                case NOT_FOUND:
                    return "No encontramos la información pedida.";
                case ALREADY_EXISTS:
                    return "Ese dato ya existe.";
                default:
                    break;
            }
        }
        if (error instanceof FirebaseAuthException) {
            return deAuth(error);
        }
        return "Ocurrió un problema inesperado. Inténtalo de nuevo.";
    }

    // Errores de inicio de sesión y registro (Firebase Authentication)
    public static String deAuth(Throwable error) {
        if (error instanceof FirebaseNetworkException) {
            return "Revisa tu conexión a internet e inténtalo de nuevo.";
        }
        if (error instanceof FirebaseTooManyRequestsException) {
            return "Hiciste demasiados intentos seguidos. Espera unos minutos y vuelve a probar.";
        }
        if (error instanceof FirebaseAuthException) {
            switch (((FirebaseAuthException) error).getErrorCode()) {
                case "ERROR_INVALID_EMAIL":
                    return "El correo no tiene un formato válido.";
                case "ERROR_WRONG_PASSWORD":
                case "ERROR_USER_NOT_FOUND":
                case "ERROR_INVALID_CREDENTIAL":
                    return "Correo o contraseña incorrectos.";
                case "ERROR_EMAIL_ALREADY_IN_USE":
                    return "Ya existe una cuenta con ese correo. Prueba iniciando sesión.";
                case "ERROR_WEAK_PASSWORD":
                    return "La contraseña es muy débil. Usa al menos 6 caracteres.";
                case "ERROR_USER_DISABLED":
                    return "Esta cuenta fue deshabilitada.";
                case "ERROR_TOO_MANY_REQUESTS":
                    return "Hiciste demasiados intentos seguidos. Espera unos minutos y vuelve a probar.";
                default:
                    break;
            }
        }
        return "No pudimos validar tu cuenta. Revisa tus datos e inténtalo de nuevo.";
    }

    // Errores de la base de datos MySQL Server (JDBC)
    public static String deMySql(SQLException error) {
        switch (error.getErrorCode()) {
            case 1045:
                return "El usuario o la contraseña de MySQL son incorrectos. Revisa local.properties.";
            case 1049:
                return "La base de datos cira_quizz no existe. Ejecuta el script schema.sql en MySQL Server.";
            case 1146:
                return "Faltan tablas en MySQL. Ejecuta el script schema.sql en MySQL Server.";
            case 1251:
                return "El método de autenticación del usuario MySQL no es compatible con este conector.";
            default:
                break;
        }
        String detalle = error.getMessage() == null ? "" : error.getMessage();
        if (detalle.contains("Public Key Retrieval")) {
            return "MySQL rechazó la clave pública. Revisa allowPublicKeyRetrieval=true en la conexión.";
        }
        if (detalle.contains("Communications link failure") || detalle.contains("timed out")
                || detalle.contains("refused") || detalle.contains("Connection")
                || "08S01".equals(error.getSQLState()) || "08001".equals(error.getSQLState())) {
            return "No pudimos conectar con MySQL Server. Revisa que el servicio esté encendido y que "
                    + "el host y el puerto en local.properties sean correctos.";
        }
        return "Ocurrió un problema con MySQL Server. Inténtalo de nuevo.";
    }
}