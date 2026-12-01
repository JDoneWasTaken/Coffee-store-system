package my.edu.mckl.finalassignment.exception;

/**
 * Common parent of every application-specific exception in the store
 * (not found, duplicate, in use, out of stock, invalid operation).
 *
 * Keeping them under one type shows inheritance in action and means a new
 * kind of store error only has to extend this class.
 */
public abstract class StoreException extends RuntimeException {

    protected StoreException(String message) {
        super(message);
    }
}
