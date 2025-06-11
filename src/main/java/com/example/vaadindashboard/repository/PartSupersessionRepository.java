package com.example.vaadindashboard.repository;

import com.example.vaadindashboard.model.Part;
import com.example.vaadindashboard.model.PartSupersession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PartSupersessionRepository extends JpaRepository<PartSupersession, Long> {
    
    // Find all supersessions for a specific part (current part)
    List<PartSupersession> findByPart(Part part);
    Page<PartSupersession> findByPart(Part part, Pageable pageable);
    
    // Find all current parts that supersede a specific part
    List<PartSupersession> findBySupersededPart(Part supersededPart);
    Page<PartSupersession> findBySupersededPart(Part supersededPart, Pageable pageable);
    
    // Check if a specific supersession relationship exists
    boolean existsByPartAndSupersededPart(Part part, Part supersededPart);
    
    // Check if a part has any supersession records
    boolean existsByPart(Part part);
    boolean existsBySupersededPart(Part supersededPart);
    
    // Find a specific supersession by part and superseded part
    Optional<PartSupersession> findByPartAndSupersededPart(Part part, Part supersededPart);
    
    // Find supersessions with optional filters
    @Query("""
        SELECT ps FROM PartSupersession ps 
        WHERE (:partId IS NULL OR ps.part.id = :partId)
        AND (:supersededPartId IS NULL OR ps.supersededPart.id = :supersededPartId)
        ORDER BY ps.createdAt DESC
        """)
    Page<PartSupersession> search(
        @Param("partId") Long partId,
        @Param("supersededPartId") Long supersededPartId,
        Pageable pageable
    );
}
