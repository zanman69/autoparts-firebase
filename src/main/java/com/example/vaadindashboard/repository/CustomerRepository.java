package com.example.vaadindashboard.repository;

import com.example.vaadindashboard.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    @Query(value = "SELECT * FROM wp_zbs_contacts " +
            "WHERE LOWER(zbsc_fname) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
            "OR LOWER(zbsc_lname) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
            "LIMIT 50", nativeQuery = true)
    List<Customer> searchByName(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM Customer c WHERE c.email = :email")
    boolean existsByEmail(@Param("email") String email);
}
