package my.edu.mckl.finalassignment.exception;

/**
 * Thrown when saving a record would break a uniqueness rule (e.g., a duplicate customer email).
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
