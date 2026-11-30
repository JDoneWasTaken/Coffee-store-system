package my.edu.mckl.finalassignment.exception;

/**
 * Thrown when an action breaks a business rule, such as cancelling an order that has already shipped.
 */
public class InvalidOperationException extends RuntimeException {

    public InvalidOperationException(String message) {
        super(message);
    }
}
