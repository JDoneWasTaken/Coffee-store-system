package my.edu.mckl.finalassignment.service;

import my.edu.mckl.finalassignment.model.Customer;

import java.util.List;

/**
 * Business operations for managing customers.
 */
public interface CustomerService {

    List<Customer> findAll();

    List<Customer> search(String keyword);

    Customer findById(Long id);

    Customer create(Customer customer);

    Customer update(Long id, Customer details);

    void delete(Long id);
}
