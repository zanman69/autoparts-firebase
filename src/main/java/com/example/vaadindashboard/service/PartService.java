package com.example.vaadindashboard.service;

import com.example.vaadindashboard.exception.ResourceNotFoundException;
import com.example.vaadindashboard.model.Part;
import com.example.vaadindashboard.repository.PartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.example.vaadindashboard.exception.ResourceAlreadyExistsException;

@Slf4j
@Service
@RequiredArgsConstructor
public class PartService {

    private final PartRepository partRepository;
    private final EntityManager entityManager;
    
    /**
     * Create a new part
     */
    public Part create(Part part) {
        log.debug("Creating new part: {}", part);
        
        // Check if part number already exists
        if (partRepository.existsByPartNumber(part.getPartNumber())) {
            throw new ResourceAlreadyExistsException("Part with number " + part.getPartNumber() + " already exists");
        }
        
        part.setActive(true);
        return partRepository.save(part);
    }
    
    /**
     * Update an existing part
     */
    public Part update(Long id, Part partDetails) {
        log.debug("Updating part with id {}: {}", id, partDetails);
        
        Part part = partRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Part not found with id: " + id));
            
        // Check if part number is being changed and if it already exists
        if (!part.getPartNumber().equals(partDetails.getPartNumber()) && 
            partRepository.existsByPartNumber(partDetails.getPartNumber())) {
            throw new ResourceAlreadyExistsException("Part with number " + partDetails.getPartNumber() + " already exists");
        }
        
        part.setPartNumber(partDetails.getPartNumber());
        part.setName(partDetails.getName());
        part.setDescription(partDetails.getDescription());
        part.setPrice(partDetails.getPrice());
        part.setQuantityInStock(partDetails.getQuantityInStock());
        
        return partRepository.save(part);
    }
    
    /**
     * Delete a part by ID
     */
    public void delete(Long id) {
        log.debug("Deleting part with id: {}", id);
        
        Part part = partRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Part not found with id: " + id));
            
        part.setActive(false);
        partRepository.save(part);
    }

    /**
     * Find all parts with pagination
     */
    public Page<Part> findAll(Pageable pageable) {
        log.debug("Fetching all parts with pagination: {}", pageable);
        return partRepository.findAll(pageable);
    }
    
    /**
     * Find all parts without pagination
     */
    public List<Part> findAll() {
        log.debug("Fetching all parts");
        return partRepository.findAll();
    }
    
    /**
     * Save all parts in batch, updating existing parts with matching part numbers
     */
    public List<Part> saveAll(List<Part> parts) {
        log.debug("Saving {} parts in batch with duplicate handling", parts.size());
        List<Part> savedParts = new ArrayList<>();
        
        for (Part part : parts) {
            // Skip parts without a part number
            if (part.getPartNumber() == null || part.getPartNumber().trim().isEmpty()) {
                log.warn("Skipping part with null or empty part number");
                continue;
            }

            // Try to find an existing part with the same part number
            partRepository.findByPartNumber(part.getPartNumber())
                .ifPresentOrElse(
                    // If part exists, update its fields
                    existingPart -> {
                        existingPart.setName(part.getName());
                        existingPart.setDescription(part.getDescription());
                        existingPart.setCategory(part.getCategory());
                        
                        // Handle quantity in stock - ensure it's not negative
                        Integer quantity = part.getQuantityInStock();
                        if (quantity == null || quantity < 0) {
                            quantity = 0;
                        }
                        existingPart.setQuantityInStock(quantity);
                        
                        // Ensure price is not null and not negative
                        if (part.getPrice() == null || part.getPrice().compareTo(BigDecimal.ZERO) < 0) {
                            existingPart.setPrice(BigDecimal.ZERO);
                        } else {
                            existingPart.setPrice(part.getPrice());
                        }
                        
                        existingPart.setActive(part.isActive());
                        existingPart.setUpdatedAt(LocalDateTime.now());
                        try {
                            savedParts.add(partRepository.save(existingPart));
                            log.debug("Updated existing part: {}", part.getPartNumber());
                        } catch (jakarta.validation.ConstraintViolationException | DataIntegrityViolationException | PersistenceException e) {
                            log.warn("Skipping part {} due to validation error: {}", part.getPartNumber(), e.getMessage());
                            entityManager.clear();
                        }
                    },
                    // If part doesn't exist, save as new
                    () -> {
                        part.setCreatedAt(LocalDateTime.now());
                        part.setActive(true); // Ensure new parts are active by default
                        
                        // Handle quantity in stock - ensure it's not negative
                        Integer quantity = part.getQuantityInStock();
                        if (quantity == null || quantity < 0) {
                            quantity = 0;
                        }
                        part.setQuantityInStock(quantity);
                        
                        // Ensure price is not null
                        if (part.getPrice() == null || part.getPrice().compareTo(BigDecimal.ZERO) < 0) {
                            part.setPrice(BigDecimal.ZERO);
                        }
                        
                        try {
                            savedParts.add(partRepository.save(part));
                            log.debug("Created new part: {}", part.getPartNumber());
                        } catch (jakarta.validation.ConstraintViolationException | DataIntegrityViolationException | PersistenceException e) {
                            log.warn("Skipping part {} due to validation error: {}", part.getPartNumber(), e.getMessage());
                            entityManager.clear();
                        }
                    }
                );
        }
        
        return savedParts;
    }

    /**
     * Find all active parts
     */
    public List<Part> findAllActive() {
        log.debug("Fetching all active parts");
        return partRepository.findByActiveTrue();
    }

    /**
     * Find part by ID
     */
    public Part findById(Long id) {
        log.debug("Fetching part with id: {}", id);
        return partRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Part not found with id: " + id));
    }

    /**
     * Search parts with optional filter
     */
    public Page<Part> search(String filter, Pageable pageable) {
        log.debug("Searching parts with filter: {}", filter);
        if (filter == null || filter.isEmpty()) {
            return partRepository.findAllActive(pageable);
        }
        String searchTerm = "%" + filter.toLowerCase() + "%";
        return partRepository.search(searchTerm, pageable);
    }
    
    /**
     * Find part by part number
     */
    public Optional<Part> findByPartNumber(String partNumber) {
        log.debug("Fetching part with number: {}", partNumber);
        return partRepository.findByPartNumber(partNumber);
    }

    /**
     * Save a new or update an existing part
     */
    @Transactional
    public Part save(Part part) {
        log.debug("Saving part: {}", part);
        
        // Set timestamps
        if (part.getId() == null) {
            part.setCreatedAt(java.time.LocalDateTime.now());
        } else {
            part.setUpdatedAt(java.time.LocalDateTime.now());
        }
        
        return partRepository.save(part);
    }

    /**
     * Delete a part by ID
     */
    @Transactional
    public void deleteById(Long id) {
        log.debug("Deleting part with id: {}", id);
        Part part = partRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Part not found with id: " + id));
        partRepository.delete(part);
    }

    /**
     * Update stock quantity for a part
     */
    @Transactional
    public Part updateStockQuantity(Long partId, int quantityChange) {
        log.debug("Updating stock quantity for part id: {} by {}", partId, quantityChange);
        
        Part part = partRepository.findById(partId)
            .orElseThrow(() -> new ResourceNotFoundException("Part not found with id: " + partId));
            
        int newQuantity = part.getQuantityInStock() + quantityChange;
        if (newQuantity < 0) {
            throw new IllegalStateException("Insufficient stock for part: " + part.getPartNumber());
        }
        
        part.setQuantityInStock(newQuantity);
        return partRepository.save(part);
    }

    /**
     * Toggle active status of a part
     */
    @Transactional
    public Part toggleActiveStatus(Long partId) {
        log.debug("Toggling active status for part id: {}", partId);
        Part part = partRepository.findById(partId)
            .orElseThrow(() -> new ResourceNotFoundException("Part not found with id: " + partId));
        
        part.setActive(!part.isActive());
        part.setUpdatedAt(java.time.LocalDateTime.now());
        return partRepository.save(part);
    }

    /**
     * Check if a part number already exists
     */
    public boolean partNumberExists(String partNumber) {
        return partRepository.existsByPartNumber(partNumber);
    }

    /**
     * Check if a part number exists for a different part (for updates)
     */
    public boolean partNumberExistsForOtherPart(String partNumber, Long partId) {
        return partRepository.findByPartNumber(partNumber)
            .map(part -> !part.getId().equals(partId))
            .orElse(false);
    }

    /**
     * Update part price
     */
    @Transactional
    public Part updatePrice(Long partId, BigDecimal newPrice) {
        log.debug("Updating price for part id: {} to {}", partId, newPrice);
        Part part = partRepository.findById(partId)
            .orElseThrow(() -> new ResourceNotFoundException("Part not found with id: " + partId));
        
        part.setPrice(newPrice);
        part.setUpdatedAt(java.time.LocalDateTime.now());
        return partRepository.save(part);
    }
}
