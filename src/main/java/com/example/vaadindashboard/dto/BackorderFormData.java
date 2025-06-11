package com.example.vaadindashboard.dto;

import com.example.vaadindashboard.model.Customer;
import com.example.vaadindashboard.model.OrderStatus;
import com.example.vaadindashboard.model.Product;
import lombok.Data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
public class BackorderFormData {
    private Long id;
    private String orderNumber;
    private Customer customer;
    private LocalDate orderDate;
    private LocalDate expectedCompletionDate;
    private OrderStatus status;
    private String notes;
    private List<OrderItemDto> items = new ArrayList<>();
    
    @Data
    public static class OrderItemDto {
        private Product product;
        private int quantity;
        private double unitPrice;
    }
}
