package com.example.vaadindashboard.service;

import com.example.vaadindashboard.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface CustomerService {
    List<Customer> findAll();
    Page<Customer> findAll(Pageable pageable);
    Optional<Customer> findById(Long id);
    Customer save(Customer customer);
    void deleteById(Long id);
    boolean existsByEmail(String email);
    List<Customer> search(String searchTerm);
    
    List<Customer> search(String searchTerm, int offset, int limit);
    
    int countSearchResults(String searchTerm);
}
