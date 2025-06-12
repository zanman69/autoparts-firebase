package com.example.vaadindashboard.service;

import com.example.vaadindashboard.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ProductService {
    // Basic CRUD operations
    List<Product> findAll();
    Page<Product> findAll(Pageable pageable);
    Optional<Product> findById(Long id);
    Product save(Product product);
    void deleteById(Long id);
    boolean existsByPartNumber(String partNumber);
    
    // Search operations with pagination
    Page<Product> search(String searchType, String searchTerm, Pageable pageable);
    Page<Product> findLowStockItems(int threshold, Pageable pageable);
    
    // Specific search methods with pagination
    Page<Product> searchByPartNumber(String partNumber, Pageable pageable);
    Page<Product> searchByDoverPn(String doverPn, Pageable pageable);
    Page<Product> searchByMpdPn(String mpdPn, Pageable pageable);
    Page<Product> searchByMasterpartsPn(String masterpartsPn, Pageable pageable);
    Page<Product> searchByProductName(String productName, Pageable pageable);
    
    // Legacy methods for backward compatibility
    default List<Product> search(String searchType, String searchTerm) {
        return search(searchType, searchTerm, Pageable.unpaged()).getContent();
    }
    
    default List<Product> findLowStockItems(int threshold) {
        return findLowStockItems(threshold, Pageable.unpaged()).getContent();
    }
    
    default List<Product> searchByPartNumber(String partNumber) {
        return searchByPartNumber(partNumber, Pageable.unpaged()).getContent();
    }
    
    default List<Product> searchByDoverPn(String doverPn) {
        return searchByDoverPn(doverPn, Pageable.unpaged()).getContent();
    }
    
    default List<Product> searchByMpdPn(String mpdPn) {
        return searchByMpdPn(mpdPn, Pageable.unpaged()).getContent();
    }
    
    default List<Product> searchByMasterpartsPn(String masterpartsPn) {
        return searchByMasterpartsPn(masterpartsPn, Pageable.unpaged()).getContent();
    }
    
    default List<Product> searchByProductName(String productName) {
        return searchByProductName(productName, Pageable.unpaged()).getContent();
    }
}
