package com.example.vaadindashboard.service;

import com.example.vaadindashboard.exception.ResourceAlreadyExistsException;
import com.example.vaadindashboard.exception.ResourceNotFoundException;
import com.example.vaadindashboard.model.Part;
import com.example.vaadindashboard.model.Supplier;
import com.example.vaadindashboard.model.SupplierPart;
import com.example.vaadindashboard.repository.PartRepository;
import com.example.vaadindashboard.repository.SupplierPartRepository;
import com.example.vaadindashboard.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierPartService {

    private final SupplierPartRepository supplierPartRepository;
    private final SupplierRepository supplierRepository;
    private final PartRepository partRepository;
    private final PartService partService;
    private final SupplierService supplierService;

    /**
     * Find all supplier-part relationships
     */
    public Page<SupplierPart> findAll(Pageable pageable) {
        log.debug("Fetching all supplier-part relationships with pagination: {}", pageable);
        return supplierPartRepository.findAll(pageable);
    }

    /**
     * Find supplier-part relationship by ID
     */
    public Optional<SupplierPart> findById(Long id) {
        log.debug("Fetching supplier-part relationship with id: {}", id);
        return supplierPartRepository.findById(id);
    }

    /**
     * Find all supplier-part relationships for a specific part
     */
    public Page<SupplierPart> findByPart(Part part, Pageable pageable) {
        log.debug("Fetching supplier-part relationships for part id: {}", part.getId());
        return supplierPartRepository.findByPart(part, pageable);
    }

    /**
     * Find all supplier-part relationships for a specific supplier
     */
    public Page<SupplierPart> findBySupplier(Supplier supplier, Pageable pageable) {
        log.debug("Fetching supplier-part relationships for supplier id: {}", supplier.getId());
        return supplierPartRepository.findBySupplier(supplier, pageable);
    }

    /**
     * Create a new supplier-part relationship
     */
    @Transactional
    public SupplierPart create(SupplierPart supplierPart) {
        log.debug("Creating new supplier-part relationship: {}", supplierPart);
        
        // Validate supplier and part exist
        Supplier supplier = supplierService.findById(supplierPart.getSupplier().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + supplierPart.getSupplier().getId()));
        
        Part part = partService.findById(supplierPart.getPart().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Part not found with id: " + supplierPart.getPart().getId()));
        
        // Check if relationship already exists
        if (supplierPartRepository.existsBySupplierAndPart(supplier, part)) {
            throw new ResourceAlreadyExistsException("This supplier already supplies the specified part");
        }
        
        // Set the bidirectional relationship
        supplierPart.setSupplier(supplier);
        supplierPart.setPart(part);
        
        // If this is the first supplier for the part, set as primary
        if (supplierPartRepository.countByPart(part) == 0) {
            supplierPart.setPrimarySupplier(true);
        } else if (supplierPart.isPrimarySupplier()) {
            // If setting as primary, unset any existing primary
            unsetExistingPrimarySupplier(part);
        }
        
        return supplierPartRepository.save(supplierPart);
    }

    /**
     * Update an existing supplier-part relationship
     */
    @Transactional
    public SupplierPart update(SupplierPart supplierPart) {
        log.debug("Updating supplier-part relationship: {}", supplierPart);
        
        SupplierPart existing = supplierPartRepository.findById(supplierPart.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Supplier-part relationship not found with id: " + supplierPart.getId()));
        
        // Update fields
        existing.setSupplierPartNumber(supplierPart.getSupplierPartNumber());
        existing.setPrice(supplierPart.getPrice());
        existing.setLeadTimeDays(supplierPart.getLeadTimeDays());
        
        // Handle primary supplier change
        if (supplierPart.isPrimarySupplier() != existing.isPrimarySupplier()) {
            if (supplierPart.isPrimarySupplier()) {
                unsetExistingPrimarySupplier(existing.getPart());
            }
            existing.setPrimarySupplier(supplierPart.isPrimarySupplier());
        }
        
        return supplierPartRepository.save(existing);
    }

    /**
     * Delete a supplier-part relationship by ID
     */
    @Transactional
    public void deleteById(Long id) {
        log.debug("Deleting supplier-part relationship with id: {}", id);
        SupplierPart supplierPart = supplierPartRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Supplier-part relationship not found with id: " + id));
        
        boolean wasPrimary = supplierPart.isPrimarySupplier();
        Part part = supplierPart.getPart();
        
        supplierPartRepository.delete(supplierPart);
        
        // If we deleted the primary supplier, set a new one if available
        if (wasPrimary) {
            setNewPrimarySupplier(part);
        }
    }

    /**
     * Set a supplier as the primary supplier for a part
     */
    @Transactional
    public SupplierPart setPrimarySupplier(Long supplierPartId) {
        log.debug("Setting supplier-part relationship as primary: {}", supplierPartId);
        
        SupplierPart supplierPart = supplierPartRepository.findById(supplierPartId)
            .orElseThrow(() -> new ResourceNotFoundException("Supplier-part relationship not found with id: " + supplierPartId));
        
        if (!supplierPart.isPrimarySupplier()) {
            unsetExistingPrimarySupplier(supplierPart.getPart());
            supplierPart.setPrimarySupplier(true);
            return supplierPartRepository.save(supplierPart);
        }
        
        return supplierPart;
    }

    /**
     * Find the primary supplier for a part
     */
    public Optional<SupplierPart> findPrimarySupplierForPart(Part part) {
        log.debug("Finding primary supplier for part id: {}", part.getId());
        return supplierPartRepository.findByPartAndPrimarySupplierTrue(part);
    }

    /**
     * Update the price for a supplier-part relationship
     */
    @Transactional
    public SupplierPart updatePrice(Long supplierPartId, BigDecimal newPrice) {
        log.debug("Updating price for supplier-part id: {} to {}", supplierPartId, newPrice);
        
        SupplierPart supplierPart = supplierPartRepository.findById(supplierPartId)
            .orElseThrow(() -> new ResourceNotFoundException("Supplier-part relationship not found with id: " + supplierPartId));
        
        supplierPart.setPrice(newPrice);
        return supplierPartRepository.save(supplierPart);
    }

    /**
     * Update the lead time for a supplier-part relationship
     */
    @Transactional
    public SupplierPart updateLeadTime(Long supplierPartId, Integer leadTimeDays) {
        log.debug("Updating lead time for supplier-part id: {} to {} days", supplierPartId, leadTimeDays);
        
        SupplierPart supplierPart = supplierPartRepository.findById(supplierPartId)
            .orElseThrow(() -> new ResourceNotFoundException("Supplier-part relationship not found with id: " + supplierPartId));
        
        supplierPart.setLeadTimeDays(leadTimeDays);
        return supplierPartRepository.save(supplierPart);
    }

    /**
     * Helper method to unset the existing primary supplier for a part
     */
    private void unsetExistingPrimarySupplier(Part part) {
        log.debug("Unsetting existing primary supplier for part id: {}", part.getId());
        supplierPartRepository.findByPartAndPrimarySupplierTrue(part).ifPresent(existingPrimary -> {
            if (!existingPrimary.equals(part)) {
                existingPrimary.setPrimarySupplier(false);
                supplierPartRepository.save(existingPrimary);
            }
        });
    }

    /**
     * Helper method to set a new primary supplier for a part
     */
    private void setNewPrimarySupplier(Part part) {
        log.debug("Setting new primary supplier for part id: {}", part.getId());
        supplierPartRepository.findFirstByPartOrderById(part).ifPresent(newPrimary -> {
            newPrimary.setPrimarySupplier(true);
            supplierPartRepository.save(newPrimary);
        });
    }
}
