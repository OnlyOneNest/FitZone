package cl.duoc.fitzone.dao;

// Excepción personalizada para atrapar errores SQL y mostrar mensajes claros en la interfaz
public class PersistenciaException extends Exception {
    public PersistenciaException(String message) {
        super(message);
    }

    public PersistenciaException(String message, Throwable cause) {
        super(message, cause);
    }
}