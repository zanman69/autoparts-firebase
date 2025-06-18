package com.example.vaadindashboard.util;

import com.example.vaadindashboard.dto.BackorderFormData;
import java.math.BigDecimal;
import java.util.List;

public class BackorderValidator {
    
    /**
     * Validates the backorder form data
     * @param formData The backorder form data to validate
     * @throws IllegalArgumentException if validation fails
     */
    public static void validateBackorder(BackorderFormData formData) {
        if (formData == null) {
            throw new IllegalArgumentException("Backorder data cannot be null");
        }
        
        if (formData.getCustomer() == null) {
            throw new IllegalArgumentException("Customer is required");
        }
        
        if (formData.getOrderDate() == null) {
            throw new IllegalArgumentException("Order date is required");
        }
        
        if (formData.getStatus() == null) {
            throw new IllegalArgumentException("Status is required");
        }
        
        validateItems(formData.getItems());
    }
    
    /**
     * Validates the list of backorder items
     * @param items The list of backorder items to validate
     * @throws IllegalArgumentException if validation fails
     */
    public static void validateItems(List<BackorderFormData.OrderItemDto> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("At least one order item is required");
        }
        
        for (int i = 0; i < items.size(); i++) {
            BackorderFormData.OrderItemDto item = items.get(i);
            if (item.getProduct() == null) {
                throw new IllegalArgumentException(String.format("Product is required for item %d", i + 1));
            }
            if (item.getQuantity() <= 0) {
                throw new IllegalArgumentException(String.format("Quantity must be greater than 0 for item %d", i + 1));
            }
            if (item.getUnitPrice() <= 0) {
                throw new IllegalArgumentException(String.format("Unit price must be greater than 0 for item %d", i + 1));
            }
        }
    }
}
