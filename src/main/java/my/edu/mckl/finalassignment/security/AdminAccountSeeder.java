package my.edu.mckl.finalassignment.security;

import my.edu.mckl.finalassignment.model.Role;
import my.edu.mckl.finalassignment.model.User;
import my.edu.mckl.finalassignment.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Creates the one and only administrator the first time the app starts (if mydb.sql did not already).
 * It does nothing if an admin exists, and the sign-up page can only create customers,
 * so there is never more than one admin. Email and password come from application.properties.
 */
@Component
public class AdminAccountSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final String adminEmail;
    private final String adminPassword;

    public AdminAccountSeeder(UserRepository userRepository,
                              @Value("${app.admin.email:admin@coffee.com}") String adminEmail,
                              @Value("${app.admin.password:Admin@123}") String adminPassword) {
        this.userRepository = userRepository;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (userRepository.existsByRole(Role.ADMIN)) {
            return;
        }
        User admin = new User("Administrator", adminEmail, "0000000000", "Store office");
        admin.setPassword(adminPassword);
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);
    }
}
