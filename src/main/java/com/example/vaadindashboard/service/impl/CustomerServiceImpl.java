package com.example.vaadindashboard.service.impl;

import com.example.vaadindashboard.model.Customer;
import com.example.vaadindashboard.repository.CustomerRepository;
import com.example.vaadindashboard.service.CustomerService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Customer> findAll(Pageable pageable) {
        return customerRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Customer> findById(Long id) {
        return customerRepository.findById(id);
    }

    @Override
    public Customer save(Customer customer) {
        return customerRepository.save(customer);
    }

    @Override
    public void deleteById(Long id) {
        customerRepository.deleteById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Customer> search(String searchTerm) {
        if (!StringUtils.hasText(searchTerm)) {
            return List.of();
        }
        // Search in name, email, or phone
        return customerRepository.searchByNameEmailOrPhone(searchTerm.toLowerCase());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return customerRepository.existsByEmail(email);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Customer> search(String searchTerm, int offset, int limit) {
        if (!StringUtils.hasText(searchTerm)) {
            return List.of();
        }
        return customerRepository.searchByNameEmailOrPhonePaginated(
            searchTerm.toLowerCase(), 
            offset, 
            limit
        );
    }
    
    @Override
    @Transactional(readOnly = true)
    public int countSearchResults(String searchTerm) {
        if (!StringUtils.hasText(searchTerm)) {
            return 0;
        }
        return customerRepository.countSearchResults(searchTerm.toLowerCase());
    }
}
