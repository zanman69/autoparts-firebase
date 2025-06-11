package com.example.vaadindashboard.repository;

import com.example.vaadindashboard.model.Part;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PartRepository extends JpaRepository<Part, Long> {
    Optional<Part> findByPartNumber(String partNumber);
    List<Part> findByCategory(String category);
    List<Part> findByActiveTrue();
    Page<Part> findByActiveTrue(Pageable pageable);
    boolean existsByPartNumber(String partNumber);
    
    @Query("SELECT p FROM Part p WHERE p.active = true AND (" +
           "LOWER(p.partNumber) LIKE LOWER(concat('%', :keyword, '%')) OR " +
           "LOWER(p.name) LIKE LOWER(concat('%', :keyword, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(concat('%', :keyword, '%')))")
    Page<Part> search(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT p FROM Part p WHERE p.active = true")
    Page<Part> findAllActive(Pageable pageable);
}
