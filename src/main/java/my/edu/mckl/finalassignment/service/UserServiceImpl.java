package my.edu.mckl.finalassignment.service;

import my.edu.mckl.finalassignment.exception.DuplicateResourceException;
import my.edu.mckl.finalassignment.exception.ResourceInUseException;
import my.edu.mckl.finalassignment.exception.ResourceNotFoundException;
import my.edu.mckl.finalassignment.model.Role;
import my.edu.mckl.finalassignment.model.User;
import my.edu.mckl.finalassignment.repository.UserRepository;
import my.edu.mckl.finalassignment.repository.OrderRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public UserServiceImpl(UserRepository userRepository, OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findByRole(Role.CUSTOMER, Sort.by("userId"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        return userRepository.findByRoleAndNameContainingIgnoreCase(Role.CUSTOMER, keyword.trim(), Sort.by("userId"));
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    @Override
    public User create(User user) {
        user.setUserId(null); // always insert a new row, never overwrite one
        if (user.getRole() == null) {
            user.setRole(Role.CUSTOMER);
        }
        user.setEmail(normalizeEmail(user.getEmail()));

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateResourceException("A user with email " + user.getEmail() + " already exists.");
        }
        return userRepository.save(user);
    }

    @Override
    public User update(Long id, User details) {
        User existing = findById(id);
        String email = normalizeEmail(details.getEmail());

        if (userRepository.existsByEmailAndUserIdNot(email, id)) {
            throw new DuplicateResourceException("A user with email " + email + " already exists.");
        }

        existing.setName(details.getName());
        existing.setEmail(email);
        existing.setPhone(details.getPhone());
        existing.setAddress(details.getAddress());
        return userRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        User existing = findById(id);

        if (existing.getRole() == Role.ADMIN) {
            throw new ResourceInUseException("The admin account cannot be deleted.");
        }
        if (orderRepository.existsByUserUserId(id)) {
            throw new ResourceInUseException("User " + existing.getName()
                    + " cannot be deleted because they have existing orders.");
        }
        userRepository.delete(existing);
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}
