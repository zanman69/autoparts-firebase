package com.example.vaadindashboard.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@ToString(exclude = "items")
@Entity
@Table(name = "backorders")
public class Backorder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String orderNumber;
    
    @ManyToOne(fetch = FetchType.EAGER)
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
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Backorder backorder = (Backorder) o;
        return Objects.equals(id, backorder.id) &&
               Objects.equals(orderNumber, backorder.orderNumber) &&
               Objects.equals(orderDate, backorder.orderDate) &&
               status == backorder.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, orderNumber, orderDate, status);
    }
}
