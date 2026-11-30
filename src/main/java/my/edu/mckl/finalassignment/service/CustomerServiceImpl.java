package my.edu.mckl.finalassignment.service;

import my.edu.mckl.finalassignment.exception.DuplicateResourceException;
import my.edu.mckl.finalassignment.exception.ResourceInUseException;
import my.edu.mckl.finalassignment.exception.ResourceNotFoundException;
import my.edu.mckl.finalassignment.model.Customer;
import my.edu.mckl.finalassignment.repository.CustomerRepository;
import my.edu.mckl.finalassignment.repository.OrderRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository, OrderRepository orderRepository) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Customer> findAll() {
        return customerRepository.findAll(Sort.by("name"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Customer> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        return customerRepository.findByNameContainingIgnoreCase(keyword.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    @Override
    public Customer create(Customer customer) {
        customer.setCustomerId(null); // always insert a new row, never overwrite one
        customer.setEmail(normalizeEmail(customer.getEmail()));

        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new DuplicateResourceException("A customer with email " + customer.getEmail() + " already exists.");
        }
        return customerRepository.save(customer);
    }

    @Override
    public Customer update(Long id, Customer details) {
        Customer existing = findById(id);
        String email = normalizeEmail(details.getEmail());

        if (customerRepository.existsByEmailAndCustomerIdNot(email, id)) {
            throw new DuplicateResourceException("A customer with email " + email + " already exists.");
        }

        existing.setName(details.getName());
        existing.setEmail(email);
        existing.setPhone(details.getPhone());
        existing.setAddress(details.getAddress());
        return customerRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        Customer existing = findById(id);

        if (orderRepository.existsByCustomerCustomerId(id)) {
            throw new ResourceInUseException("Customer " + existing.getName()
                    + " cannot be deleted because they have existing orders.");
        }
        customerRepository.delete(existing);
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}
