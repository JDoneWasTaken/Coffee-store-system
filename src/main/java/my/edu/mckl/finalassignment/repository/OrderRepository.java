package my.edu.mckl.finalassignment.repository;

import my.edu.mckl.finalassignment.model.Order;
import my.edu.mckl.finalassignment.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findAllByOrderByOrderDateDesc();

    List<Order> findByCustomerCustomerIdOrderByOrderDateDesc(Long customerId);

    List<Order> findByStatusOrderByOrderDateDesc(OrderStatus status);

    boolean existsByCustomerCustomerId(Long customerId);
}
