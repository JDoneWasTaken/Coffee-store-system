package my.edu.mckl.finalassignment.controller;

import jakarta.validation.Valid;
import my.edu.mckl.finalassignment.dataTransfer.SignupForm;
import my.edu.mckl.finalassignment.exception.DuplicateResourceException;
import my.edu.mckl.finalassignment.security.CurrentUser;
import my.edu.mckl.finalassignment.model.Role;
import my.edu.mckl.finalassignment.model.User;
import my.edu.mckl.finalassignment.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Login page, user sign-up page and the "no permission" page.
 * The actual login check (POST /login) and logout (POST /logout) are done by Spring Security.
 */
@Controller
public class AuthController {

    private final UserService userService;
    private final CurrentUser currentUser;

    public AuthController(UserService userService, CurrentUser currentUser) {
        this.userService = userService;
        this.currentUser = currentUser;
    }

    @GetMapping("/login")
    public String login() {
        // Someone who is already logged in has no need for the login page.
        return currentUser.isLoggedIn() ? "redirect:/homepage" : "login";
    }

    @GetMapping("/signup")
    public String showSignupForm(Model model) {
        if (currentUser.isLoggedIn()) {
            return "redirect:/homepage";
        }
        model.addAttribute("signupForm", new SignupForm());
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute("signupForm") SignupForm form,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        // The two password boxes must match (only checked once each box is filled in correctly).
        if (!result.hasFieldErrors("password") && !result.hasFieldErrors("confirmPassword")
                && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }

        if (!result.hasErrors()) {
            try {
                // Sign-up can only ever create a CUSTOMER, never an admin.
                User user = new User(form.getName().trim(), form.getEmail(),
                        form.getPhone().trim(), form.getAddress().trim());
                user.setPassword(form.getPassword());
                user.setRole(Role.CUSTOMER);
                userService.create(user); // trims/lower-cases the email and rejects duplicates
            } catch (DuplicateResourceException ex) {
                result.rejectValue("email", "duplicate", "An account with this email already exists");
            }
        }
        if (result.hasErrors()) {
            return "signup";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Account created. You can now log in.");
        return "redirect:/login";
    }

    @GetMapping("/access-denied")
    public String accessDenied(Model model) {
        model.addAttribute("status", 403);
        model.addAttribute("error", "Forbidden");
        model.addAttribute("message", "You do not have permission to view that page.");
        return "error"; // reuses the shared error page
    }
}
