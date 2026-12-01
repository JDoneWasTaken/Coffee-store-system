package my.edu.mckl.finalassignment.dataTransfer;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * One line on the "create order" form: which bean, bag size, grind, and how many bags.
 */
public class OrderItemForm {

    @NotNull(message = "Please select a product")
    private Long productId;

    @NotNull(message = "Please select a bag size")
    private Long bagSizeId;

    @NotNull(message = "Please select a grind option")
    private Long grindId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Max(value = 99, message = "Quantity cannot exceed 99")
    private Integer quantity = 1;

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getBagSizeId() {
        return bagSizeId;
    }

    public void setBagSizeId(Long bagSizeId) {
        this.bagSizeId = bagSizeId;
    }

    public Long getGrindId() {
        return grindId;
    }

    public void setGrindId(Long grindId) {
        this.grindId = grindId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
