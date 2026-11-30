package my.edu.mckl.finalassignment.repository;

import my.edu.mckl.finalassignment.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrderOrdersId(Long ordersId);

    List<OrderItem> findByProductProductId(Long productId);
}
