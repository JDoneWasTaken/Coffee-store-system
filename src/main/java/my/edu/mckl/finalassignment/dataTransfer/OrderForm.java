package my.edu.mckl.finalassignment.dataTransfer;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Data submitted from the "create order" form: a user plus one or more item lines.
 * Kept separate from the Order entity so the form only accepts the fields a user should set.
 */
public class OrderForm {

    @NotNull(message = "Please select a user")
    private Long userId;

    @Valid
    @NotEmpty(message = "An order needs at least one item")
    private List<OrderItemForm> items = new ArrayList<>();

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<OrderItemForm> getItems() {
        return items;
    }

    public void setItems(List<OrderItemForm> items) {
        this.items = items;
    }
}
