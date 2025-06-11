package com.example.vaadindashboard.service.impl;

import com.example.vaadindashboard.model.Backorder;
import com.example.vaadindashboard.model.Customer;
import com.example.vaadindashboard.repository.BackorderRepository;
import com.example.vaadindashboard.service.BackorderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BackorderServiceImpl implements BackorderService {

    private final BackorderRepository backorderRepository;

    public BackorderServiceImpl(BackorderRepository backorderRepository) {
        this.backorderRepository = backorderRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Backorder> findAll() {
        return backorderRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Backorder> findAll(Pageable pageable) {
        return backorderRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Backorder> findById(Long id) {
        return backorderRepository.findById(id);
    }

    @Override
    public Backorder save(Backorder backorder) {
        return backorderRepository.save(backorder);
    }

    @Override
    public void deleteById(Long id) {
        backorderRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByOrderNumber(String orderNumber) {
        return backorderRepository.existsByOrderNumber(orderNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Backorder> findByCustomer(Customer customer) {
        return backorderRepository.findByCustomer(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Backorder> search(String searchTerm) {
        return backorderRepository.findByOrderNumberContainingIgnoreCase(searchTerm);
    }
}
