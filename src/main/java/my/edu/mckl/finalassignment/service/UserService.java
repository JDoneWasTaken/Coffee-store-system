package my.edu.mckl.finalassignment.service;

import my.edu.mckl.finalassignment.model.User;

import java.util.List;

/**
 * Business operations for managing users.
 */
public interface UserService {

    List<User> findAll();

    List<User> search(String keyword);

    User findById(Long id);

    User create(User user);

    User update(Long id, User details);

    void delete(Long id);
}
