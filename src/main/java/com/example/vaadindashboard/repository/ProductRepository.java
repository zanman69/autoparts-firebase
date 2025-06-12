package com.example.vaadindashboard.repository;

import com.example.vaadindashboard.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // Search by part number with pagination
    @Query("SELECT p FROM Product p WHERE LOWER(p.partNumber) LIKE LOWER(CONCAT('%', :partNumber, '%'))")
    Page<Product> findByPartNumberContainingIgnoreCase(@Param("partNumber") String partNumber, Pageable pageable);
    
    // Search by product name with pagination
    @Query("SELECT p FROM Product p WHERE LOWER(p.productName) LIKE LOWER(CONCAT('%', :productName, '%'))")
    Page<Product> findByProductNameContainingIgnoreCase(@Param("productName") String productName, Pageable pageable);
    
    // Search by any search term across part number or name
    @Query("SELECT p FROM Product p WHERE " +
           "LOWER(p.partNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.productName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Product> searchProducts(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    // Stub methods to maintain compatibility with the service layer
    default Page<Product> findByDoverPnContainingIgnoreCase(String doverPn, Pageable pageable) {
        return Page.empty();
    }
    
    default Page<Product> findByMpdPnContainingIgnoreCase(String mpdPn, Pageable pageable) {
        return Page.empty();
    }
    
    default Page<Product> findByMasterpartsPnContainingIgnoreCase(String masterpartsPn, Pageable pageable) {
        return Page.empty();
    }
    
    // Find low stock items with pagination
    @Query("SELECT p FROM Product p WHERE p.qtyInStock < :threshold")
    Page<Product> findByQtyInStockLessThan(@Param("threshold") Integer threshold, Pageable pageable);
    
    // Check if part number exists
    boolean existsByPartNumber(String partNumber);
    
    // Legacy methods for backward compatibility
    default List<Product> findByPartNumberContainingIgnoreCase(String partNumber) {
        return findByPartNumberContainingIgnoreCase(partNumber, Pageable.unpaged()).getContent();
    }
    
    default List<Product> findByProductNameContainingIgnoreCase(String productName) {
        return findByProductNameContainingIgnoreCase(productName, Pageable.unpaged()).getContent();
    }
    
    default List<Product> findByDoverPnContainingIgnoreCase(String doverPn) {
        return findByDoverPnContainingIgnoreCase(doverPn, Pageable.unpaged()).getContent();
    }
    
    default List<Product> findByMpdPnContainingIgnoreCase(String mpdPn) {
        return findByMpdPnContainingIgnoreCase(mpdPn, Pageable.unpaged()).getContent();
    }
    
    default List<Product> findByMasterpartsPnContainingIgnoreCase(String masterpartsPn) {
        return findByMasterpartsPnContainingIgnoreCase(masterpartsPn, Pageable.unpaged()).getContent();
    }
    
    default List<Product> searchProducts(String searchTerm) {
        return searchProducts(searchTerm, Pageable.unpaged()).getContent();
    }
    
    default List<Product> findByQtyInStockLessThan(Integer threshold) {
        return findByQtyInStockLessThan(threshold, Pageable.unpaged()).getContent();
    }
}
