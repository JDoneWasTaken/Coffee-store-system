package my.edu.mckl.finalassignment.controller;

import jakarta.validation.Valid;
import my.edu.mckl.finalassignment.exception.DuplicateResourceException;
import my.edu.mckl.finalassignment.exception.ResourceInUseException;
import my.edu.mckl.finalassignment.model.Category;
import my.edu.mckl.finalassignment.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles the category pages: list (with search), create, edit and delete.
 */
@Controller
@RequestMapping("/categories")
public class CategoryController {

    private static final String FORM_VIEW = "category/form";

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("categories", categoryService.search(keyword));
        model.addAttribute("keyword", keyword);
        return "category/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("category", new Category());
        return FORM_VIEW;
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("category") Category category,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            categoryService.create(category);
        } catch (DuplicateResourceException ex) {
            result.rejectValue("name", "duplicate", ex.getMessage());
            return FORM_VIEW;
        }
        redirectAttributes.addFlashAttribute("successMessage", "Category " + category.getName() + " was added.");
        return "redirect:/categories";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.findById(id));
        return FORM_VIEW;
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("category") Category category,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        category.setCategoryId(id); // keep the form in edit mode if we need to show it again
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            categoryService.update(id, category);
        } catch (DuplicateResourceException ex) {
            result.rejectValue("name", "duplicate", ex.getMessage());
            return FORM_VIEW;
        }
        redirectAttributes.addFlashAttribute("successMessage", "Category " + category.getName() + " was updated.");
        return "redirect:/categories";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Category was deleted.");
        } catch (ResourceInUseException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/categories";
    }
}
