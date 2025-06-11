package com.example.vaadindashboard.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "backorders")
public class Backorder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String orderNumber;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @Column(nullable = false)
    private LocalDate orderDate;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;
    
    @OneToMany(mappedBy = "backorder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BackorderItem> items = new ArrayList<>();
    
    // Helper methods
    public void addItem(BackorderItem item) {
        items.add(item);
        item.setBackorder(this);
    }
    
    public void removeItem(BackorderItem item) {
        items.remove(item);
        item.setBackorder(null);
    }
    
    public int getTotalItems() {
        return items.stream().mapToInt(BackorderItem::getQuantity).sum();
    }
}
