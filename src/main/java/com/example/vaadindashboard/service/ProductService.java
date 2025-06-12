package com.example.vaadindashboard.service;

import com.example.vaadindashboard.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ProductService {
    List<Product> findAll();
    Page<Product> findAll(Pageable pageable);
    Optional<Product> findById(Long id);
    Product save(Product product);
    void deleteById(Long id);
    boolean existsByPartNumber(String partNumber);
    List<Product> search(String searchType, String searchTerm);
    List<Product> findLowStockItems(int threshold);
    List<Product> searchByPartNumber(String partNumber);
    List<Product> searchByDoverPn(String doverPn);
    List<Product> searchByMpdPn(String mpdPn);
    List<Product> searchByMasterpartsPn(String masterpartsPn);
    List<Product> searchByProductName(String productName);
}
