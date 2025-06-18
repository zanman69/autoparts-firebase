package com.example.vaadindashboard.util;

import com.example.vaadindashboard.dto.BackorderFormData;
import com.example.vaadindashboard.model.Customer;
import com.example.vaadindashboard.model.OrderStatus;
import com.example.vaadindashboard.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BackorderValidatorTest {

    private BackorderFormData validFormData;
    private BackorderFormData.OrderItemDto validItem;
    private Customer testCustomer;
    private Product testProduct;

    private Product createTestProduct(Long id, String name, BigDecimal price) {
        Product product = new Product();
        product.setId(id);
        product.setProductName(name);
        product.setUnitPrice(price);
        return product;
    }

    @BeforeEach
    void setUp() {
        // Create test customer
        testCustomer = new Customer();
        testCustomer.setId(1L);
        testCustomer.setFirstName("John");
        testCustomer.setLastName("Doe");

        // Create test product
        testProduct = createTestProduct(1L, "Test Product", BigDecimal.valueOf(19.99));

        // Create valid order item
        validItem = new BackorderFormData.OrderItemDto();
        validItem.setProduct(testProduct);
        validItem.setQuantity(2);
        validItem.setUnitPrice(19.99);

        // Create valid form data
        validFormData = new BackorderFormData();
        validFormData.setCustomer(testCustomer);
        validFormData.setOrderDate(LocalDate.now());
        validFormData.setStatus(OrderStatus.PENDING);
        validFormData.setItems(new ArrayList<>(List.of(validItem)));
    }

    @Test
    void validateBackorder_WithValidData_ShouldNotThrowException() {
        assertDoesNotThrow(() -> BackorderValidator.validateBackorder(validFormData));
    }

    @Test
    void validateBackorder_WithNullFormData_ShouldThrowException() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> BackorderValidator.validateBackorder(null)
        );
        assertEquals("Backorder data cannot be null", exception.getMessage());
    }

    @Test
    void validateBackorder_WithNullCustomer_ShouldThrowException() {
        validFormData.setCustomer(null);
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> BackorderValidator.validateBackorder(validFormData)
        );
        assertEquals("Customer is required", exception.getMessage());
    }

    @Test
    void validateBackorder_WithNullOrderDate_ShouldThrowException() {
        validFormData.setOrderDate(null);
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> BackorderValidator.validateBackorder(validFormData)
        );
        assertEquals("Order date is required", exception.getMessage());
    }

    @Test
    void validateBackorder_WithNullStatus_ShouldThrowException() {
        validFormData.setStatus(null);
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> BackorderValidator.validateBackorder(validFormData)
        );
        assertEquals("Status is required", exception.getMessage());
    }

    @Test
    void validateItems_WithNullItems_ShouldThrowException() {
        validFormData.setItems(null);
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> BackorderValidator.validateBackorder(validFormData)
        );
        assertEquals("At least one order item is required", exception.getMessage());
    }

    @Test
    void validateItems_WithEmptyItems_ShouldThrowException() {
        validFormData.setItems(new ArrayList<>());
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> BackorderValidator.validateBackorder(validFormData)
        );
        assertEquals("At least one order item is required", exception.getMessage());
    }

    @Test
    void validateItems_WithNullProduct_ShouldThrowException() {
        validItem.setProduct(null);
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> BackorderValidator.validateBackorder(validFormData)
        );
        assertEquals("Product is required for item 1", exception.getMessage());
    }

    @Test
    void validateItems_WithZeroQuantity_ShouldThrowException() {
        validItem.setQuantity(0);
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> BackorderValidator.validateBackorder(validFormData)
        );
        assertEquals("Quantity must be greater than 0 for item 1", exception.getMessage());
    }

    @Test
    void validateItems_WithNegativeQuantity_ShouldThrowException() {
        validItem.setQuantity(-1);
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> BackorderValidator.validateBackorder(validFormData)
        );
        assertEquals("Quantity must be greater than 0 for item 1", exception.getMessage());
    }

    @Test
    void validateItems_WithZeroUnitPrice_ShouldThrowException() {
        validItem.setUnitPrice(0.0);
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> BackorderValidator.validateBackorder(validFormData)
        );
        assertEquals("Unit price must be greater than 0 for item 1", exception.getMessage());
    }

    @Test
    void validateItems_WithNegativeUnitPrice_ShouldThrowException() {
        validItem.setUnitPrice(-10.0);
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> BackorderValidator.validateBackorder(validFormData)
        );
        assertEquals("Unit price must be greater than 0 for item 1", exception.getMessage());
    }

    @Test
    void validateItems_WithMultipleItems_ShouldCheckAllItems() {
        // First valid item is already set up in @BeforeEach
        
        // Add a second invalid item
        BackorderFormData.OrderItemDto invalidItem = new BackorderFormData.OrderItemDto();
        invalidItem.setProduct(testProduct);
        invalidItem.setQuantity(0); // Invalid quantity
        invalidItem.setUnitPrice(10.0);
        
        validFormData.getItems().add(invalidItem);
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> BackorderValidator.validateBackorder(validFormData)
        );
        assertEquals("Quantity must be greater than 0 for item 2", exception.getMessage());
    }
}
