package com.example.vaadindashboard.repository;

import com.example.vaadindashboard.model.Backorder;
import com.example.vaadindashboard.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface BackorderRepository extends JpaRepository<Backorder, Long>, JpaSpecificationExecutor<Backorder> {
    boolean existsByOrderNumber(String orderNumber);
    List<Backorder> findByOrderNumberContainingIgnoreCase(String orderNumber);
    List<Backorder> findByCustomer(Customer customer);
}
