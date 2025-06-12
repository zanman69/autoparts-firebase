package com.example.vaadindashboard.service.impl;

import com.example.vaadindashboard.model.Product;
import com.example.vaadindashboard.repository.ProductRepository;
import com.example.vaadindashboard.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    // Default page size is now defined in the controller
    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> findAll(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    public Product save(Product product) {
        return productRepository.save(product);
    }

    @Override
    public void deleteById(Long id) {
        productRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByPartNumber(String partNumber) {
        return productRepository.existsByPartNumber(partNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> search(String searchType, String searchTerm, Pageable pageable) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return Page.empty();
        }
        
        return switch (searchType) {
            case "Internal PN" -> searchByPartNumber(searchTerm, pageable);
            case "Product Name" -> searchByProductName(searchTerm, pageable);
            default -> productRepository.searchProducts(searchTerm, pageable);
        };
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> searchByPartNumber(String partNumber, Pageable pageable) {
        return productRepository.findByPartNumberContainingIgnoreCase(partNumber, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> searchByDoverPn(String doverPn, Pageable pageable) {
        // Not supported in the parts table
        return Page.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> searchByMpdPn(String mpdPn, Pageable pageable) {
        // Not supported in the parts table
        return Page.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> searchByMasterpartsPn(String masterpartsPn, Pageable pageable) {
        // Not supported in the parts table
        return Page.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> searchByProductName(String productName, Pageable pageable) {
        return productRepository.findByProductNameContainingIgnoreCase(productName, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> findLowStockItems(int threshold, Pageable pageable) {
        return productRepository.findByQtyInStockLessThan(threshold, pageable);
    }

    // Legacy method implementations (delegating to paginated versions)
    @Override
    @Transactional(readOnly = true)
    public List<Product> searchByPartNumber(String partNumber) {
        return searchByPartNumber(partNumber, Pageable.unpaged()).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> searchByDoverPn(String doverPn) {
        return searchByDoverPn(doverPn, Pageable.unpaged()).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> searchByMpdPn(String mpdPn) {
        return searchByMpdPn(mpdPn, Pageable.unpaged()).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> searchByMasterpartsPn(String masterpartsPn) {
        return searchByMasterpartsPn(masterpartsPn, Pageable.unpaged()).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> searchByProductName(String productName) {
        return searchByProductName(productName, Pageable.unpaged()).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findLowStockItems(int threshold) {
        return findLowStockItems(threshold, Pageable.unpaged()).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> search(String searchType, String searchTerm) {
        return search(searchType, searchTerm, Pageable.unpaged()).getContent();
    }
}
