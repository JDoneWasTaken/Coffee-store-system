package my.edu.mckl.finalassignment.repository;

import my.edu.mckl.finalassignment.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    boolean existsByProductProductId(Long productId);

    boolean existsByBagSizeBagSizeId(Long bagSizeId);

    boolean existsByGrindOptionGrindId(Long grindId);
}
