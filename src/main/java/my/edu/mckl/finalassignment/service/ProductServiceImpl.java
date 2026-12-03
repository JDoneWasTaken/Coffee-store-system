package my.edu.mckl.finalassignment.service;

import my.edu.mckl.finalassignment.exception.ResourceInUseException;
import my.edu.mckl.finalassignment.exception.ResourceNotFoundException;
import my.edu.mckl.finalassignment.model.Category;
import my.edu.mckl.finalassignment.model.Product;
import my.edu.mckl.finalassignment.repository.CategoryRepository;
import my.edu.mckl.finalassignment.repository.OrderItemRepository;
import my.edu.mckl.finalassignment.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final OrderItemRepository orderItemRepository;

    public ProductServiceImpl(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            OrderItemRepository orderItemRepository
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productRepository.findAll(Sort.by("productId"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findByCategoryId(Long categoryId) {
        if (categoryId == null) {
            return findAll();
        }
        return productRepository.findByCategoryCategoryId(categoryId, Sort.by("productId"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        return productRepository.findByNameContainingIgnoreCase(keyword.trim(), Sort.by("productId"));
    }

    @Override
    @Transactional(readOnly = true)
    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }

    @Override
    public Product create(Product product, Long categoryId) {
        product.setProductId(null); // always insert a new row, never overwrite one
        product.setName(normalizeName(product.getName()));
        product.setCategory(resolveCategory(categoryId, product.getCategory()));
        return productRepository.save(product);
    }

    @Override
    public Product update(Long id, Product details, Long categoryId) {
        Product existing = findById(id);
        Category category = resolveCategory(categoryId, details.getCategory());

        existing.setName(normalizeName(details.getName()));
        existing.setBasePrice(details.getBasePrice());
        existing.setDescription(details.getDescription());
        existing.setStock(details.getStock());
        existing.setCategory(category);
        return productRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        Product existing = findById(id);

        if (orderItemRepository.existsByProductProductId(id)) {
            throw new ResourceInUseException("Product " + existing.getName()
                    + " cannot be deleted because it is referenced by existing orders.");
        }
        productRepository.delete(existing);
    }

    private Category resolveCategory(Long categoryId, Category fallbackCategory) {
        Long targetId = categoryId != null
                ? categoryId
                : (fallbackCategory != null ? fallbackCategory.getCategoryId() : null);

        if (targetId == null) {
            throw new ResourceNotFoundException("Category", null);
        }

        return categoryRepository.findById(targetId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", targetId));
    }

    private String normalizeName(String name) {
        return name == null ? null : name.trim();
    }
}