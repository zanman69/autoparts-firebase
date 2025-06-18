package com.example.vaadindashboard.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import java.math.BigDecimal;
import java.util.Objects;

@Getter
@Setter
@ToString(exclude = {"backorder", "product"})
@Entity
@Table(name = "backorder_items")
public class BackorderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "backorder_id", nullable = false)
    private Backorder backorder;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @Column(nullable = false)
    private int quantity;
    
    @Column(nullable = false)
    private BigDecimal unitPrice;
    
    // Calculate the total price for this line item
    public BigDecimal getTotalPrice() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BackorderItem that = (BackorderItem) o;
        return quantity == that.quantity &&
               Objects.equals(id, that.id) &&
               Objects.equals(product, that.product) &&
               Objects.equals(unitPrice, that.unitPrice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, product, quantity, unitPrice);
    }
}
