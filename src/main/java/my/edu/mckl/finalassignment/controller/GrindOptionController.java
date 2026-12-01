package my.edu.mckl.finalassignment.controller;

import jakarta.validation.Valid;
import my.edu.mckl.finalassignment.exception.DuplicateResourceException;
import my.edu.mckl.finalassignment.exception.ResourceInUseException;
import my.edu.mckl.finalassignment.model.GrindOption;
import my.edu.mckl.finalassignment.service.GrindOptionService;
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
 * Handles the grind option pages: list, create, edit and delete.
 */
@Controller
@RequestMapping("/grind-options")
public class GrindOptionController {

    private static final String FORM_VIEW = "grind/form";

    private final GrindOptionService grindOptionService;

    public GrindOptionController(GrindOptionService grindOptionService) {
        this.grindOptionService = grindOptionService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("grindOptions", grindOptionService.findAll());
        return "grind/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("grindOption", new GrindOption());
        return FORM_VIEW;
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("grindOption") GrindOption grindOption,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            grindOptionService.create(grindOption);
        } catch (DuplicateResourceException ex) {
            result.rejectValue("name", "duplicate", ex.getMessage());
            return FORM_VIEW;
        }
        redirectAttributes.addFlashAttribute("successMessage", "Grind option " + grindOption.getName() + " was added.");
        return "redirect:/grind-options";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("grindOption", grindOptionService.findById(id));
        return FORM_VIEW;
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("grindOption") GrindOption grindOption,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        grindOption.setGrindId(id); // keep the form in edit mode if we need to show it again
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            grindOptionService.update(id, grindOption);
        } catch (DuplicateResourceException ex) {
            result.rejectValue("name", "duplicate", ex.getMessage());
            return FORM_VIEW;
        }
        redirectAttributes.addFlashAttribute("successMessage", "Grind option " + grindOption.getName() + " was updated.");
        return "redirect:/grind-options";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            grindOptionService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Grind option was deleted.");
        } catch (ResourceInUseException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/grind-options";
    }
}
