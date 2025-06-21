package com.example.vaadindashboard.repository;

import com.example.vaadindashboard.model.Backorder;
import com.example.vaadindashboard.model.Customer;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface BackorderRepository extends JpaRepository<Backorder, Long>, JpaSpecificationExecutor<Backorder> {
    boolean existsByOrderNumber(String orderNumber);
    
    @EntityGraph(attributePaths = {"customer"})
    List<Backorder> findAll();
    
    @EntityGraph(attributePaths = {"customer"})
    List<Backorder> findByOrderNumberContainingIgnoreCase(String orderNumber);
    
    @EntityGraph(attributePaths = {"customer"})
    List<Backorder> findByCustomer(Customer customer);
    
    @EntityGraph(attributePaths = {"customer"})
    Optional<Backorder> findById(Long id);
}
