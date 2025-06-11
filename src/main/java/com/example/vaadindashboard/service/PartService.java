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
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PartService {

    private final PartRepository partRepository;

    /**
     * Find all parts with pagination
     */
    public Page<Part> findAll(Pageable pageable) {
        log.debug("Fetching all parts with pagination: {}", pageable);
        return partRepository.findAll(pageable);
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
    public Optional<Part> findById(Long id) {
        log.debug("Fetching part with id: {}", id);
        return partRepository.findById(id);
    }

    /**
     * Find part by part number
     */
    public Optional<Part> findByPartNumber(String partNumber) {
        log.debug("Fetching part with number: {}", partNumber);
        return partRepository.findByPartNumber(partNumber);
    }

    /**
     * Search parts by keyword (searches in part number and description)
     */
    public Page<Part> search(String keyword, Pageable pageable) {
        log.debug("Searching parts with keyword: {}", keyword);
        if (keyword == null || keyword.trim().isEmpty()) {
            return partRepository.findAll(pageable);
        }
        return partRepository.search(keyword.trim(), pageable);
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
        
        int newQuantity = (part.getStockQuantity() != null ? part.getStockQuantity() : 0) + quantityChange;
        if (newQuantity < 0) {
            throw new IllegalStateException("Insufficient stock for part: " + part.getPartNumber());
        }
        
        part.setStockQuantity(newQuantity);
        part.setUpdatedAt(java.time.LocalDateTime.now());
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
