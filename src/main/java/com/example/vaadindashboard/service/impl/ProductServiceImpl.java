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
    public boolean existsBySku(String sku) {
        return productRepository.existsBySku(sku);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> search(String searchTerm) {
        return productRepository.findByNameContainingIgnoreCaseOrSkuContainingIgnoreCase(
            searchTerm, searchTerm);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> findLowStockItems(int threshold) {
        return productRepository.findByStockQuantityLessThan(threshold);
    }
}
