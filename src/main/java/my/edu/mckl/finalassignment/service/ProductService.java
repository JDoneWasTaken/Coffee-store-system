package my.edu.mckl.finalassignment.service;

import my.edu.mckl.finalassignment.model.Product;
import java.util.List;

public interface ProductService {

    List<Product> findAll();

    List<Product> findByCategoryId(Long categoryId);

    List<Product> search(String keyword);

    Product findById(Long id);

    Product create(Product product, Long categoryId);

    Product update(Long id, Product details, Long categoryId);

    void delete(Long id);
}