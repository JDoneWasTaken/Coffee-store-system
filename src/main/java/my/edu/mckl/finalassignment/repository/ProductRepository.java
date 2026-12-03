package my.edu.mckl.finalassignment.repository;

import my.edu.mckl.finalassignment.model.Product;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsByCategoryCategoryId(Long categoryId);

    List<Product> findByCategoryCategoryId(Long categoryId, Sort sort);

    List<Product> findByNameContainingIgnoreCase(String name, Sort sort);

    List<Product> findByStockGreaterThan(Integer stock);
}
