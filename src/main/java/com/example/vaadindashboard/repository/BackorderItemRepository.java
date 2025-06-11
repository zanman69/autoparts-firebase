package com.example.vaadindashboard.repository;

import com.example.vaadindashboard.model.BackorderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BackorderItemRepository extends JpaRepository<BackorderItem, Long> {
    void deleteByBackorderId(Long backorderId);
}
