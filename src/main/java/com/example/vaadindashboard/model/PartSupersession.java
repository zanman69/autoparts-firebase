package com.example.vaadindashboard.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * Represents a relationship where one part supersedes another part.
 * This is used when a part is replaced by a newer or different part number.
 */
@Data
@Entity
@Table(name = "part_supersessions",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"part_id", "superseded_part_id"}
    )
)
public class PartSupersession {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "part_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Part part;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "superseded_part_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Part supersededPart;
    
    @Column(columnDefinition = "TEXT")
    private String reason;
    
    @Column(name = "effective_date")
    private LocalDateTime effectiveDate;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Creates a new PartSupersession with the given part and superseded part.
     */
    public static PartSupersession of(Part part, Part supersededPart, String reason) {
        PartSupersession ps = new PartSupersession();
        ps.setPart(part);
        ps.setSupersededPart(supersededPart);
        ps.setReason(reason);
        ps.setEffectiveDate(LocalDateTime.now());
        return ps;
    }
}
