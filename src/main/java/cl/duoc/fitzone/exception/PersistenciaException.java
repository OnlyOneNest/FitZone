package cl.duoc.fitzone.exception;

/**
 * Excepción técnica que encapsula fallos de conexión o consultas SQL en la capa DAO,
 * evitando exponer detalles internos de JDBC hacia la interfaz gráfica.
 */
public class PersistenciaException extends Exception {

    // Conserva el mensaje legible y la causa original (SQLException)
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}