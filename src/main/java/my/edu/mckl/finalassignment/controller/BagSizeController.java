package my.edu.mckl.finalassignment.controller;

import jakarta.validation.Valid;
import my.edu.mckl.finalassignment.exception.DuplicateResourceException;
import my.edu.mckl.finalassignment.exception.ResourceInUseException;
import my.edu.mckl.finalassignment.model.BagSize;
import my.edu.mckl.finalassignment.service.BagSizeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles the bag size pages: list, create, edit and delete.
 */
@Controller
@RequestMapping("/bag-sizes")
public class BagSizeController {

    private static final String FORM_VIEW = "bagsize/form";

    private final BagSizeService bagSizeService;

    public BagSizeController(BagSizeService bagSizeService) {
        this.bagSizeService = bagSizeService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("bagSizes", bagSizeService.findAll());
        return "bagsize/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("bagSize", new BagSize());
        return FORM_VIEW;
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("bagSize") BagSize bagSize,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            bagSizeService.create(bagSize);
        } catch (DuplicateResourceException ex) {
            result.rejectValue("weightGrams", "duplicate", ex.getMessage());
            return FORM_VIEW;
        }
        redirectAttributes.addFlashAttribute("successMessage", "Bag size " + bagSize.getDisplayLabel() + " was added.");
        return "redirect:/bag-sizes";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("bagSize", bagSizeService.findById(id));
        return FORM_VIEW;
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("bagSize") BagSize bagSize,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        bagSize.setBagSizeId(id); // keep the form in edit mode if we need to show it again
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            bagSizeService.update(id, bagSize);
        } catch (DuplicateResourceException ex) {
            result.rejectValue("weightGrams", "duplicate", ex.getMessage());
            return FORM_VIEW;
        }
        redirectAttributes.addFlashAttribute("successMessage", "Bag size " + bagSize.getDisplayLabel() + " was updated.");
        return "redirect:/bag-sizes";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bagSizeService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Bag size was deleted.");
        } catch (ResourceInUseException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/bag-sizes";
    }
}
