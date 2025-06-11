package com.example.vaadindashboard.service;

import com.example.vaadindashboard.exception.ResourceAlreadyExistsException;
import com.example.vaadindashboard.exception.ResourceInUseException;
import com.example.vaadindashboard.exception.ResourceNotFoundException;
import com.example.vaadindashboard.model.Part;
import com.example.vaadindashboard.model.PartSupersession;
import com.example.vaadindashboard.repository.PartRepository;
import com.example.vaadindashboard.repository.PartSupersessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PartSupersessionService {

    private final PartSupersessionRepository partSupersessionRepository;
    private final PartRepository partRepository;
    private final PartService partService;

    /**
     * Find all part supersessions with pagination
     */
    public Page<PartSupersession> findAll(Pageable pageable) {
        log.debug("Fetching all part supersessions with pagination: {}", pageable);
        return partSupersessionRepository.findAll(pageable);
    }

    /**
     * Find a part supersession by ID
     */
    public Optional<PartSupersession> findById(Long id) {
        log.debug("Fetching part supersession with id: {}", id);
        return partSupersessionRepository.findById(id);
    }

    /**
     * Search for part supersessions with optional filters
     * @param partId Filter by part ID (current part)
     * @param supersededPartId Filter by superseded part ID
     * @param pageable Pagination information
     * @return Page of matching part supersessions
     */
    public Page<PartSupersession> searchSupersessions(
            Long partId, 
            Long supersededPartId, 
            Pageable pageable) {
        log.debug("Searching part supersessions with partId={}, supersededPartId={}", partId, supersededPartId);
        return partSupersessionRepository.search(partId, supersededPartId, pageable);
    }

    /**
     * Find all supersessions for a specific part
     */
    public Page<PartSupersession> findByPart(Part part, Pageable pageable) {
        log.debug("Fetching supersessions for part id: {}", part.getId());
        return partSupersessionRepository.findByPart(part, pageable);
    }

    /**
     * Find all current parts that supersede a specific part
     */
    public Page<PartSupersession> findBySupersededPart(Part supersededPart, Pageable pageable) {
        log.debug("Fetching current parts that supersede part id: {}", supersededPart.getId());
        return partSupersessionRepository.findBySupersededPart(supersededPart, pageable);
    }

    /**
     * Find all parts that have been superseded by a specific part
     */
    public Page<PartSupersession> findByCurrentPart(Part currentPart, Pageable pageable) {
        log.debug("Fetching parts superseded by part id: {}", currentPart.getId());
        return partSupersessionRepository.findByPart(currentPart, pageable);
    }

    /**
     * Create a new part supersession relationship
     */
    @Transactional
    public PartSupersession create(PartSupersession partSupersession) {
        log.debug("Creating new part supersession: {}", partSupersession);
        
        // Validate parts exist
        Part part = partService.findById(partSupersession.getPart().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Part not found with id: " + partSupersession.getPart().getId()));
        
        Part supersededPart = partService.findById(partSupersession.getSupersededPart().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Superseded part not found with id: " + partSupersession.getSupersededPart().getId()));
        
        // Check for circular references
        if (part.getId().equals(supersededPart.getId())) {
            throw new IllegalArgumentException("A part cannot supersede itself");
        }
        
        // Check if this supersession already exists
        if (partSupersessionRepository.existsByPartAndSupersededPart(part, supersededPart)) {
            throw new ResourceAlreadyExistsException("This supersession relationship already exists");
        }
        
        // Check for circular references in the supersession chain
        if (createsCircularReference(part, supersededPart)) {
            throw new IllegalStateException("This would create a circular reference in the supersession chain");
        }
        
        // Set the bidirectional relationship
        partSupersession.setPart(part);
        partSupersession.setSupersededPart(supersededPart);
        partSupersession.setCreatedAt(LocalDateTime.now());
        
        return partSupersessionRepository.save(partSupersession);
    }

    /**
     * Update an existing part supersession
     */
    @Transactional
    public PartSupersession update(PartSupersession partSupersession) {
        log.debug("Updating part supersession: {}", partSupersession);
        
        PartSupersession existing = partSupersessionRepository.findById(partSupersession.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Part supersession not found with id: " + partSupersession.getId()));
        
        // Update fields
        existing.setReason(partSupersession.getReason());
        existing.setEffectiveDate(partSupersession.getEffectiveDate());
        existing.setUpdatedAt(LocalDateTime.now());
        
        return partSupersessionRepository.save(existing);
    }

    /**
     * Delete a part supersession by ID
     */
    @Transactional
    public void deleteById(Long id) {
        log.debug("Deleting part supersession with id: {}", id);
        PartSupersession partSupersession = partSupersessionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Part supersession not found with id: " + id));
        
        partSupersessionRepository.delete(partSupersession);
    }

    /**
     * Check if a part has been superseded by another part
     */
    public boolean isPartSuperseded(Part part) {
        log.debug("Checking if part id: {} has been superseded", part.getId());
        return partSupersessionRepository.existsBySupersededPart(part);
    }

    /**
     * Get the current part that supersedes the given part, if any
     */
    public Optional<Part> getCurrentReplacement(Part supersededPart) {
        log.debug("Finding current replacement for superseded part id: {}", supersededPart.getId());
        return partSupersessionRepository.findBySupersededPart(supersededPart)
            .stream()
            .findFirst()
            .map(PartSupersession::getPart);
    }

    /**
     * Get all parts that have been superseded by a given part
     */
    public List<Part> getAllSupersededParts(Part currentPart) {
        log.debug("Finding all parts superseded by part id: {}", currentPart.getId());
        return partSupersessionRepository.findByPart(currentPart).stream()
            .map(PartSupersession::getSupersededPart)
            .toList();
    }

    /**
     * Check if creating this supersession would create a circular reference
     */
    /**
     * Checks if creating a supersession between part and supersededPart would create a circular reference.
     * This is package-private for testing purposes.
     */
    boolean createsCircularReference(Part part, Part supersededPart) {
        // If the part being superseded already supersedes the current part, it would create a direct circle
        if (partSupersessionRepository.existsByPartAndSupersededPart(supersededPart, part)) {
            return true;
        }
        
        // Check if the superseded part is already in the part's supersession chain
        return isInSupersessionChain(part, supersededPart);
    }

    /**
     * Recursively checks if a potentialAncestor is in the supersession chain of the given part.
     * This is package-private for testing purposes.
     * 
     * @param part The part to check the supersession chain for
     * @param potentialAncestor The part that might be in the chain
     * @return true if potentialAncestor is found in the supersession chain of part
     */
    boolean isInSupersessionChain(Part part, Part potentialAncestor) {
        // Base case: if the potential ancestor is the part itself, we have a cycle
        if (part.getId().equals(potentialAncestor.getId())) {
            return true;
        }
        
        // Get all parts that this part supersedes
        List<PartSupersession> supersessions = partSupersessionRepository.findByPart(part);
        
        // For each part that the current part supersedes, check if the potential ancestor
        // is in its supersession chain
        for (PartSupersession supersession : supersessions) {
            Part supersededPart = supersession.getSupersededPart();
            if (isInSupersessionChain(supersededPart, potentialAncestor)) {
                return true;
            }
        }
        
        return false;
    }
}
