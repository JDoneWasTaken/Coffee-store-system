package my.edu.mckl.finalassignment.service;

import my.edu.mckl.finalassignment.exception.DuplicateResourceException;
import my.edu.mckl.finalassignment.exception.ResourceInUseException;
import my.edu.mckl.finalassignment.exception.ResourceNotFoundException;
import my.edu.mckl.finalassignment.model.Category;
import my.edu.mckl.finalassignment.repository.CategoryRepository;
import my.edu.mckl.finalassignment.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return categoryRepository.findAll(Sort.by("categoryId"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        return categoryRepository.findByNameContainingIgnoreCase(keyword.trim(), Sort.by("categoryId"));
    }

    @Override
    @Transactional(readOnly = true)
    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }

    @Override
    public Category create(Category category) {
        category.setCategoryId(null); // always insert a new row, never overwrite one
        category.setName(normalizeName(category.getName()));

        if (categoryRepository.existsByNameIgnoreCase(category.getName())) {
            throw new DuplicateResourceException("A category with name " + category.getName() + " already exists.");
        }
        return categoryRepository.save(category);
    }

    @Override
    public Category update(Long id, Category details) {
        Category existing = findById(id);
        String name = normalizeName(details.getName());

        if (categoryRepository.existsByNameIgnoreCaseAndCategoryIdNot(name, id)) {
            throw new DuplicateResourceException("A category with name " + name + " already exists.");
        }

        existing.setName(name);
        existing.setDescription(details.getDescription());
        return categoryRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        Category existing = findById(id);

        if (productRepository.existsByCategoryCategoryId(id)) {
            throw new ResourceInUseException("Category " + existing.getName()
                    + " cannot be deleted because it has existing products.");
        }
        categoryRepository.delete(existing);
    }

    private String normalizeName(String name) {
        return name == null ? null : name.trim();
    }
}