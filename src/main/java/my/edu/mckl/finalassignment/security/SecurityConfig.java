package my.edu.mckl.finalassignment.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * All the "who may open which page" rules live here, in one place.
 * The first rule that matches a request wins, so specific rules come before general ones.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Anyone (even not logged in): login, sign-up, error pages and static files (CSS, background image).
                .requestMatchers("/login", "/signup", "/error", "/access-denied",
                        "/css/**", "/js/**", "/images/**", "/*.jpg", "/*.png", "/*.ico").permitAll()

                // Products: both roles can browse; only the admin can add, edit or delete.
                .requestMatchers(HttpMethod.GET, "/products/new", "/products/*/edit").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/products", "/products/*").hasAnyRole("ADMIN", "CUSTOMER")

                // Orders: both roles can list, view and place orders; only the admin can change status or delete.
                .requestMatchers("/orders/*/status", "/orders/*/delete").hasRole("ADMIN")
                .requestMatchers("/orders", "/orders/**").hasAnyRole("ADMIN", "CUSTOMER")

                // Home page for both roles.
                .requestMatchers("/", "/homepage").hasAnyRole("ADMIN", "CUSTOMER")

                // Everything else (categories, bag sizes, grind options, users, product changes) is admin only.
                .anyRequest().hasRole("ADMIN"))
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/homepage", true)
                .permitAll())
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout"))
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/access-denied"));
        return http.build();
    }
}
