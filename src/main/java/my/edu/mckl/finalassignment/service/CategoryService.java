package my.edu.mckl.finalassignment.service;

import my.edu.mckl.finalassignment.model.Category;
import java.util.List;

public interface CategoryService {

    List<Category> findAll();

    List<Category> search(String keyword);

    Category findById(Long id);

    Category create(Category category);

    Category update(Long id, Category details);

    void delete(Long id);
}
