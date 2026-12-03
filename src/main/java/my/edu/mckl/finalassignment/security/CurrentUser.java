package my.edu.mckl.finalassignment.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Answers "who is logged in right now?".
 *
 * Controllers use it to decide what to show, and the Thymeleaf templates call it as
 * ${@currentUser.admin}, ${@currentUser.displayName} and so on, so every page (including
 * the error page) can adapt its menu without each controller passing extra data.
 */
@Component("currentUser")
public class CurrentUser {

    private CustomUserDetails principal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails details) {
            return details;
        }
        return null; // not logged in
    }

    public boolean isLoggedIn() {
        return principal() != null;
    }

    public boolean isAdmin() {
        CustomUserDetails details = principal();
        return details != null && details.isAdmin();
    }

    /** The logged-in user's id, or null for the admin / a visitor. */
    public Long getUserId() {
        CustomUserDetails details = principal();
        return details == null ? null : details.getUserId();
    }

    public String getDisplayName() {
        CustomUserDetails details = principal();
        return details == null ? "" : details.getDisplayName();
    }
}
