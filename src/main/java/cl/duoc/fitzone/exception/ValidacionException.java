package cl.duoc.fitzone.exception;

/**
 * Excepción de negocio que rechaza datos vacíos, fuera de rango o con formato inválido,
 * indicando al usuario qué debe corregir en el formulario.
 */
public class ValidacionException extends Exception {

    // Recibe el mensaje descriptivo de la regla incumplida
    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}