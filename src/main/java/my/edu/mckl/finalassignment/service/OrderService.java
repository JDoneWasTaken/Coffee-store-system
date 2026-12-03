package my.edu.mckl.finalassignment.service;

import my.edu.mckl.finalassignment.dataTransfer.OrderForm;
import my.edu.mckl.finalassignment.model.Order;
import my.edu.mckl.finalassignment.model.OrderStatus;

import java.util.List;

/**
 * Business operations for placing and managing user orders.
 */
public interface OrderService {

    List<Order> findAll();

    List<Order> findByStatus(OrderStatus status);

    /** One user's own orders (optionally only one status), oldest id first. */
    List<Order> findByUserAndStatus(Long userId, OrderStatus status);

    Order findById(Long id);

    /**
     * Creates an order, prices each item and deducts stock.
     * Nothing is saved if any product does not have enough stock.
     */
    Order createOrder(OrderForm form);

    /**
     * Changes an order's status. Cancelling an order puts its stock back.
     */
    Order updateStatus(Long id, OrderStatus newStatus);

    void deleteOrder(Long id);
}
