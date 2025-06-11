package com.example.vaadindashboard.service;

import com.example.vaadindashboard.model.Backorder;
import com.example.vaadindashboard.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface BackorderService {
    List<Backorder> findAll();
    Page<Backorder> findAll(Pageable pageable);
    Optional<Backorder> findById(Long id);
    Backorder save(Backorder backorder);
    void deleteById(Long id);
    boolean existsByOrderNumber(String orderNumber);
    List<Backorder> findByCustomer(Customer customer);
    List<Backorder> search(String searchTerm);
}
