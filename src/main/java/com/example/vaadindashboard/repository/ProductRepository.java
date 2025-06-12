package com.example.vaadindashboard.repository;

import com.example.vaadindashboard.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // Search by internal part number
    List<Product> findByPartNumberContainingIgnoreCase(String partNumber);
    
    // Search by product name
    List<Product> findByProductNameContainingIgnoreCase(String productName);
    
    // Search by Dover part number
    List<Product> findByDoverPnContainingIgnoreCase(String doverPn);
    
    // Search by MPD part number
    List<Product> findByMpdPnContainingIgnoreCase(String mpdPn);
    
    // Search by Masterparts part number
    List<Product> findByMasterpartsPnContainingIgnoreCase(String masterpartsPn);
    
    // Search by any search term across multiple fields with pagination
    @Query("SELECT p FROM Product p WHERE " +
           "LOWER(p.partNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.productName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.doverPn) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.mpdPn) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.masterpartsPn) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Product> searchProducts(@Param("searchTerm") String searchTerm);
    
    // Find low stock items
    List<Product> findByQtyInStockLessThan(Integer threshold);
    
    // Check if part number exists
    boolean existsByPartNumber(String partNumber);
}
