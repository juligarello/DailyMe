package core.exception;

/**
 * Excepciones para cualquier error técnico de persistencia (SQLException, error de conexión, etc.)
 */
public class PersistenceException extends RuntimeException {

    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
