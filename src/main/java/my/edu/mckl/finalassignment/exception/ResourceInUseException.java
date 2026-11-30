package my.edu.mckl.finalassignment.exception;

/**
 * Thrown when a record cannot be deleted because other records still depend on it
 * (e.g., a customer who has orders, or a category that still has products).
 */
public class ResourceInUseException extends RuntimeException {

    public ResourceInUseException(String message) {
        super(message);
    }
}
