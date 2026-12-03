package my.edu.mckl.finalassignment.service;

import my.edu.mckl.finalassignment.dataTransfer.OrderForm;
import my.edu.mckl.finalassignment.dataTransfer.OrderItemForm;
import my.edu.mckl.finalassignment.exception.InvalidOperationException;
import my.edu.mckl.finalassignment.exception.OutOfStockException;
import my.edu.mckl.finalassignment.exception.ResourceNotFoundException;
import my.edu.mckl.finalassignment.model.BagSize;
import my.edu.mckl.finalassignment.model.User;
import my.edu.mckl.finalassignment.model.GrindOption;
import my.edu.mckl.finalassignment.model.Order;
import my.edu.mckl.finalassignment.model.OrderItem;
import my.edu.mckl.finalassignment.model.OrderStatus;
import my.edu.mckl.finalassignment.model.Product;
import my.edu.mckl.finalassignment.repository.BagSizeRepository;
import my.edu.mckl.finalassignment.repository.UserRepository;
import my.edu.mckl.finalassignment.repository.GrindOptionRepository;
import my.edu.mckl.finalassignment.repository.OrderRepository;
import my.edu.mckl.finalassignment.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    /** Statuses where the beans are still in the store, so stock can be returned. */
    private static final Set<OrderStatus> NOT_YET_SHIPPED =
            EnumSet.of(OrderStatus.PENDING, OrderStatus.PAID, OrderStatus.PROCESSING);

    /** Statuses that are final and can no longer change. */
    private static final Set<OrderStatus> FINAL_STATUSES =
            EnumSet.of(OrderStatus.DELIVERED, OrderStatus.CANCELLED);

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final BagSizeRepository bagSizeRepository;
    private final GrindOptionRepository grindOptionRepository;

    public OrderServiceImpl(OrderRepository orderRepository,
                            UserRepository userRepository,
                            ProductRepository productRepository,
                            BagSizeRepository bagSizeRepository,
                            GrindOptionRepository grindOptionRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.bagSizeRepository = bagSizeRepository;
        this.grindOptionRepository = grindOptionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return orderRepository.findAllByOrderByOrdersIdAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findByStatus(OrderStatus status) {
        if (status == null) {
            return findAll();
        }
        return orderRepository.findByStatusOrderByOrdersIdAsc(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findByUserAndStatus(Long userId, OrderStatus status) {
        List<Order> mine = orderRepository.findByUserUserIdOrderByOrdersIdAsc(userId);
        if (status == null) {
            return mine;
        }
        return mine.stream().filter(order -> order.getStatus() == status).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
    }

    @Override
    public Order createOrder(OrderForm form) {
        User user = userRepository.findById(form.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", form.getUserId()));

        Order order = new Order(user, LocalDateTime.now(), OrderStatus.PENDING);

        // Total bags requested per product, so two lines of the same bean are checked together.
        Map<Product, Integer> requestedPerProduct = new LinkedHashMap<>();

        // Step 1: build each item and lock in its price at the time of purchase.
        for (OrderItemForm line : form.getItems()) {
            Product product = productRepository.findById(line.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", line.getProductId()));
            BagSize bagSize = bagSizeRepository.findById(line.getBagSizeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Bag size", line.getBagSizeId()));
            GrindOption grind = grindOptionRepository.findById(line.getGrindId())
                    .orElseThrow(() -> new ResourceNotFoundException("Grind option", line.getGrindId()));

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setBagSize(bagSize);
            item.setGrindOption(grind);
            item.setQuantity(line.getQuantity());
            item.setUnitPrice(item.calculateUnitPrice()); // base price x bag size multiplier
            order.addOrderItem(item);

            requestedPerProduct.merge(product, line.getQuantity(), Integer::sum);
        }

        // Step 2: check every product has enough stock BEFORE changing anything.
        requestedPerProduct.forEach((product, requested) -> {
            if (!product.hasSufficientStock(requested)) {
                throw new OutOfStockException(product.getName(), product.getStock(), requested);
            }
        });

        // Step 3: all checks passed, so deduct stock and save.
        requestedPerProduct.forEach(Product::reduceStock);
        return orderRepository.save(order);
    }

    @Override
    public Order updateStatus(Long id, OrderStatus newStatus) {
        Order order = findById(id);
        OrderStatus current = order.getStatus();

        if (newStatus == null || newStatus == current) {
            return order;
        }
        if (FINAL_STATUSES.contains(current)) {
            throw new InvalidOperationException("Order #" + id + " is already " + current
                    + " and can no longer be changed.");
        }
        if (newStatus == OrderStatus.CANCELLED) {
            if (!NOT_YET_SHIPPED.contains(current)) {
                throw new InvalidOperationException("Order #" + id + " has already been shipped and cannot be cancelled.");
            }
            restoreStock(order);
        }

        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    @Override
    public void deleteOrder(Long id) {
        Order order = findById(id);

        // If the beans never left the store, put them back on the shelf.
        if (NOT_YET_SHIPPED.contains(order.getStatus())) {
            restoreStock(order);
        }
        orderRepository.delete(order);
    }

    private void restoreStock(Order order) {
        for (OrderItem item : order.getOrderItems()) {
            item.getProduct().restoreStock(item.getQuantity());
        }
    }
}
