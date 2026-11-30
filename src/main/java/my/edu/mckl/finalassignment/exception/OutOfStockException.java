package my.edu.mckl.finalassignment.exception;

/**
 * Thrown when an order asks for more bags of a product than are currently in stock.
 */
public class OutOfStockException extends RuntimeException {

    private final String productName;
    private final int available;
    private final int requested;

    public OutOfStockException(String productName, int available, int requested) {
        super("Not enough stock for " + productName + ": requested " + requested
                + ", but only " + available + " available.");
        this.productName = productName;
        this.available = available;
        this.requested = requested;
    }

    public String getProductName() {
        return productName;
    }

    public int getAvailable() {
        return available;
    }

    public int getRequested() {
        return requested;
    }
}
