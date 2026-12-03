package my.edu.mckl.finalassignment.security;

import my.edu.mckl.finalassignment.model.User;
import my.edu.mckl.finalassignment.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Tells Spring Security how to find a person when they log in:
 * look the typed email up in the users table (the admin is a user too, with role ADMIN).
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("No user found for " + email));

        // "{noop}" in front of the password tells Spring Security the password is plain text (not hashed).
        return new CustomUserDetails(user.getEmail(), "{noop}" + user.getPassword(),
                user.getRole(), user.getUserId(), user.getName());
    }
}
