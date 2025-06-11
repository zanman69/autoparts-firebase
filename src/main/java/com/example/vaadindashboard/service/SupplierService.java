package com.example.vaadindashboard.service;

import com.example.vaadindashboard.exception.ResourceNotFoundException;
import com.example.vaadindashboard.model.Supplier;
import com.example.vaadindashboard.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;

    /**
     * Find all suppliers with pagination
     */
    public Page<Supplier> findAll(Pageable pageable) {
        log.debug("Fetching all suppliers with pagination: {}", pageable);
        return supplierRepository.findAll(pageable);
    }

    /**
     * Find all suppliers
     */
    public List<Supplier> findAll() {
        log.debug("Fetching all suppliers");
        return supplierRepository.findAll();
    }

    /**
     * Find supplier by ID
     */
    public Optional<Supplier> findById(Long id) {
        log.debug("Fetching supplier with id: {}", id);
        return supplierRepository.findById(id);
    }

    /**
     * Search suppliers by name (case-insensitive partial match)
     */
    public Page<Supplier> search(String keyword, Pageable pageable) {
        log.debug("Searching suppliers with keyword: {}", keyword);
        if (keyword == null || keyword.trim().isEmpty()) {
            return supplierRepository.findAll(pageable);
        }
        return supplierRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable);
    }

    /**
     * Save a new or update an existing supplier
     */
    @Transactional
    public Supplier save(Supplier supplier) {
        log.debug("Saving supplier: {}", supplier);
        
        // Set timestamps
        if (supplier.getId() == null) {
            supplier.setCreatedAt(java.time.LocalDateTime.now());
        } else {
            supplier.setUpdatedAt(java.time.LocalDateTime.now());
        }
        
        return supplierRepository.save(supplier);
    }

    /**
     * Delete a supplier by ID
     */
    @Transactional
    public void deleteById(Long id) {
        log.debug("Deleting supplier with id: {}", id);
        Supplier supplier = supplierRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + id));
        
        // Check if supplier has associated parts before deleting
        // This is a soft check - actual constraint would be enforced at DB level
        if (supplier.getSupplierParts() != null && !supplier.getSupplierParts().isEmpty()) {
            throw new IllegalStateException("Cannot delete supplier with associated parts");
        }
        
        supplierRepository.delete(supplier);
    }

    /**
     * Check if a supplier name already exists
     */
    public boolean supplierNameExists(String name) {
        return supplierRepository.existsByName(name);
    }

    /**
     * Check if a supplier name exists for a different supplier (for updates)
     */
    public boolean supplierNameExistsForOtherSupplier(String name, Long supplierId) {
        return supplierRepository.findByNameContainingIgnoreCase(name).stream()
            .anyMatch(s -> !s.getId().equals(supplierId));
    }

    /**
     * Update supplier contact information
     */
    @Transactional
    public Supplier updateContactInfo(Long supplierId, String email, String phone, String website) {
        log.debug("Updating contact info for supplier id: {} - email: {}, phone: {}, website: {}", 
            supplierId, email, phone, website);
            
        Supplier supplier = supplierRepository.findById(supplierId)
            .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + supplierId));
        
        supplier.setContactEmail(email);
        supplier.setContactPhone(phone);
        supplier.setWebsite(website);
        supplier.setUpdatedAt(java.time.LocalDateTime.now());
        
        return supplierRepository.save(supplier);
    }
}
