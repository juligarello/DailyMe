package core.exception;

/**
 * Envuelve cualquier error técnico de persistencia (SQLException, error de conexión, etc.) 
 * en una excepción unchecked propia del dominio.
 */
public class PersistenceException extends RuntimeException {

    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
