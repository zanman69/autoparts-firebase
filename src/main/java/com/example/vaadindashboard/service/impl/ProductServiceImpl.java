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
    public List<Product> search(String searchType, String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return List.of();
        }
        
        return switch (searchType) {
            case "Internal PN" -> searchByPartNumber(searchTerm);
            case "Dover PN" -> searchByDoverPn(searchTerm);
            case "MPD PN" -> searchByMpdPn(searchTerm);
            case "Masterparts PN" -> searchByMasterpartsPn(searchTerm);
            case "Product Name" -> searchByProductName(searchTerm);
            default -> productRepository.searchProducts(searchTerm);
        };
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> searchByPartNumber(String partNumber) {
        return productRepository.findByPartNumberContainingIgnoreCase(partNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> searchByDoverPn(String doverPn) {
        return productRepository.findByDoverPnContainingIgnoreCase(doverPn);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> searchByMpdPn(String mpdPn) {
        return productRepository.findByMpdPnContainingIgnoreCase(mpdPn);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> searchByMasterpartsPn(String masterpartsPn) {
        return productRepository.findByMasterpartsPnContainingIgnoreCase(masterpartsPn);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> searchByProductName(String productName) {
        return productRepository.findByProductNameContainingIgnoreCase(productName);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findLowStockItems(int threshold) {
        return productRepository.findByQtyInStockLessThan(threshold);
    }
}
