package com.example.vaadindashboard.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "part_supersessions")
public class PartSupersession {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "superseded_part_number", nullable = false)
    private String supersededPartNumber;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_part_id", nullable = false)
    private Part currentPart;
    
    private String reason;
    
    @Column(name = "supersession_date", nullable = false)
    private LocalDateTime supersessionDate = LocalDateTime.now();
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
