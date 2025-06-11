package com.example.vaadindashboard.repository;

import com.example.vaadindashboard.model.Part;
import com.example.vaadindashboard.model.Supplier;
import com.example.vaadindashboard.model.SupplierPart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupplierPartRepository extends JpaRepository<SupplierPart, Long> {
    List<SupplierPart> findByPart(Part part);
    List<SupplierPart> findBySupplier(Supplier supplier);
    boolean existsBySupplierAndPart(Supplier supplier, Part part);
}
