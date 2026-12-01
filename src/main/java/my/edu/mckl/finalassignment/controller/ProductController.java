package my.edu.mckl.finalassignment.controller;

import jakarta.validation.Valid;
import my.edu.mckl.finalassignment.exception.ResourceInUseException;
import my.edu.mckl.finalassignment.model.Product;
import my.edu.mckl.finalassignment.service.BagSizeService;
import my.edu.mckl.finalassignment.service.CategoryService;
import my.edu.mckl.finalassignment.service.ProductService;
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

import java.util.List;

/**
 * Handles the product pages: list, detail, create, edit and delete.
 * Same layout as CustomerController, plus a category dropdown on the form.
 */
@Controller
@RequestMapping("/products")
public class ProductController {

    private static final String FORM_VIEW = "product/form";

    private final ProductService productService;
    private final CategoryService categoryService;
    private final BagSizeService bagSizeService;

    public ProductController(ProductService productService,
                             CategoryService categoryService,
                             BagSizeService bagSizeService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.bagSizeService = bagSizeService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Long categoryId,
                       Model model) {
        // A search keyword takes priority over the category filter.
        List<Product> products = (keyword != null && !keyword.isBlank())
                ? productService.search(keyword)
                : productService.findByCategoryId(categoryId);

        model.addAttribute("products", products);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategoryId", categoryId);
        return "product/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        model.addAttribute("bagSizes", bagSizeService.findAll());
        return "product/detail";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("product", new Product());
        addCategories(model);
        return FORM_VIEW;
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("product") Product product,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        checkCategorySelected(product, result);
        if (result.hasErrors()) {
            addCategories(model);
            return FORM_VIEW;
        }
        productService.create(product, product.getCategory().getCategoryId());
        redirectAttributes.addFlashAttribute("successMessage", "Product " + product.getName() + " was added.");
        return "redirect:/products";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id));
        addCategories(model);
        return FORM_VIEW;
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("product") Product product,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        product.setProductId(id); // keep the form in edit mode if we need to show it again
        checkCategorySelected(product, result);
        if (result.hasErrors()) {
            addCategories(model);
            return FORM_VIEW;
        }
        productService.update(id, product, product.getCategory().getCategoryId());
        redirectAttributes.addFlashAttribute("successMessage", "Product " + product.getName() + " was updated.");
        return "redirect:/products";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Product was deleted.");
        } catch (ResourceInUseException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/products";
    }

    /**
     * The form binds the dropdown to category.categoryId, so choosing the blank option
     * still creates a Category object (with a null id). @NotNull on Product.category
     * does not catch that, so we check it here.
     */
    private void checkCategorySelected(Product product, BindingResult result) {
        boolean missing = product.getCategory() == null || product.getCategory().getCategoryId() == null;
        if (missing && !result.hasFieldErrors("category")) {
            result.rejectValue("category", "required", "Please select a category");
        }
    }

    private void addCategories(Model model) {
        model.addAttribute("categories", categoryService.findAll());
    }
}
