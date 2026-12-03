package my.edu.mckl.finalassignment.repository;

import my.edu.mckl.finalassignment.model.Role;
import my.edu.mckl.finalassignment.model.User;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndUserIdNot(String email, Long userId);

    boolean existsByRole(Role role);

    // The admin's list pages only show customers, never the admin account itself.
    List<User> findByRole(Role role, Sort sort);

    List<User> findByRoleAndNameContainingIgnoreCase(Role role, String name, Sort sort);
}
