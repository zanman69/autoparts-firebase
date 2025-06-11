package com.example.vaadindashboard.repository;

import com.example.vaadindashboard.model.Part;
import com.example.vaadindashboard.model.Supplier;
import com.example.vaadindashboard.model.SupplierPart;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierPartRepository extends JpaRepository<SupplierPart, Long> {
    
    // Find all supplier-part relationships for a specific part
    List<SupplierPart> findByPart(Part part);
    Page<SupplierPart> findByPart(Part part, Pageable pageable);
    
    // Find all supplier-part relationships for a specific supplier
    List<SupplierPart> findBySupplier(Supplier supplier);
    Page<SupplierPart> findBySupplier(Supplier supplier, Pageable pageable);
    
    // Check if a supplier-part relationship already exists
    boolean existsBySupplierAndPart(Supplier supplier, Part part);
    
    // Find the primary supplier for a part
    Optional<SupplierPart> findByPartAndPrimarySupplierTrue(Part part);
    
    // Count supplier-part relationships for a part
    long countByPart(Part part);
    
    // Find the first supplier-part relationship for a part (ordered by ID)
    @Query("SELECT sp FROM SupplierPart sp WHERE sp.part = :part ORDER BY sp.id ASC")
    Optional<SupplierPart> findFirstByPartOrderById(@Param("part") Part part);
}
