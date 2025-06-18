package com.example.vaadindashboard.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BackorderTest {

    private Backorder backorder;
    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp() {
        backorder = new Backorder();
        backorder.setId(1L);
        backorder.setOrderNumber("BO-123");
        backorder.setOrderDate(LocalDate.now());
        backorder.setStatus(OrderStatus.PENDING);

        // Create test products
        product1 = new Product();
        product1.setId(1L);
        product1.setProductName("Test Product 1");
        product1.setUnitPrice(new BigDecimal("10.50"));
        
        product2 = new Product();
        product2.setId(2L);
        product2.setProductName("Test Product 2");
        product2.setUnitPrice(new BigDecimal("20.75"));
    }

    @Test
    void addItem_ShouldAddItemToBackorder() {
        // Given
        BackorderItem item = new BackorderItem();
        item.setProduct(product1);
        item.setQuantity(2);
        item.setUnitPrice(product1.getUnitPrice());

        // When
        backorder.addItem(item);


        // Then
        assertFalse(backorder.getItems().isEmpty(), "Items list should not be empty");
        assertEquals(1, backorder.getItems().size(), "Items list should have one item");
        assertEquals(product1.getUnitPrice(), backorder.getItems().get(0).getProduct().getUnitPrice());
        assertEquals(2, backorder.getTotalItems(), "Total items should be 2");
        assertSame(backorder, item.getBackorder(), "Backorder reference should be set");
    }

    @Test
    void removeItem_ShouldRemoveItemFromBackorder() {
        // Given
        BackorderItem item = new BackorderItem();
        item.setProduct(product1);
        item.setQuantity(1);
        item.setUnitPrice(product1.getUnitPrice());
        backorder.addItem(item);

        // When
        backorder.removeItem(item);


        // Then
        assertTrue(backorder.getItems().isEmpty(), "Items list should be empty");
        assertNull(item.getBackorder(), "Backorder reference should be null");
    }

    @Test
    void testGetTotalItems() {
        // Given
        BackorderItem item1 = new BackorderItem();
        item1.setProduct(product1);
        item1.setQuantity(2);
        item1.setUnitPrice(product1.getUnitPrice());
        
        BackorderItem item2 = new BackorderItem();
        item2.setProduct(product2);
        item2.setQuantity(3);
        item2.setUnitPrice(product2.getUnitPrice());
        
        // When
        backorder.addItem(item1);
        backorder.addItem(item2);
        
        // Then
        assertEquals(5, backorder.getTotalItems(), "Total items should be 5");
    }

    @Test
    void equalsAndHashCode_ShouldWorkCorrectly() {
        // Given
        Backorder backorder1 = new Backorder();
        backorder1.setId(1L);
        backorder1.setOrderNumber("ORDER-001");
        backorder1.setOrderDate(LocalDate.now());
        backorder1.setStatus(OrderStatus.PENDING);
        
        Backorder backorder2 = new Backorder();
        backorder2.setId(1L);
        backorder2.setOrderNumber("ORDER-001");
        backorder2.setOrderDate(LocalDate.now());
        backorder2.setStatus(OrderStatus.PENDING);
        
        assertEquals(backorder1, backorder2, "Backorders with same ID should be equal");
        assertEquals(backorder1.hashCode(), backorder2.hashCode(), "Hash codes should be equal for equal objects");
        
        // Test toString
        assertNotNull(backorder1.toString(), "toString should not return null");
    }

    @Test
    void testToString_ExcludesItems() {
        // Given
        BackorderItem item = new BackorderItem();
        item.setProduct(product1);
        item.setQuantity(1);
        item.setUnitPrice(product1.getUnitPrice());
        backorder.addItem(item);

        // When
        String toString = backorder.toString();

        // Then
        assertNotNull(toString, "toString() should not return null");
        assertFalse(toString.contains("items="), "toString() should not include items to avoid circular references");
    }
}
