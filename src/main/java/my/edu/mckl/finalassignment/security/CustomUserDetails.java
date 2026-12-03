package my.edu.mckl.finalassignment.security;

import my.edu.mckl.finalassignment.model.Role;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;

/**
 * The logged-in person, as Spring Security sees them.
 * It extends Spring's own User and adds the two extra facts our pages need:
 * which user this is (null for the admin) and the name to show in the menu bar.
 */
public class CustomUserDetails extends User {

    private static final long serialVersionUID = 1L;

    private final Role role;
    private final Long userId;
    private final String displayName;

    public CustomUserDetails(String loginName, String passwordHash, Role role, Long userId, String displayName) {
        super(loginName, passwordHash, List.of(new SimpleGrantedAuthority("ROLE_" + role.name())));
        this.role = role;
        this.userId = userId;
        this.displayName = displayName;
    }

    public Role getRole() {
        return role;
    }

    public Long getUserId() {
        return userId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
