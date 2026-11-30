package my.edu.mckl.finalassignment.exception;

/**
 * Thrown when a record (customer, order, product, etc.) cannot be found by its ID.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, Long id) {
        super(resourceName + " with ID " + id + " was not found.");
    }
}
