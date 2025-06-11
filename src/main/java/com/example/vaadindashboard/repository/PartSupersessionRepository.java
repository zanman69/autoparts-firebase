package com.example.vaadindashboard.repository;

import com.example.vaadindashboard.model.Part;
import com.example.vaadindashboard.model.PartSupersession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PartSupersessionRepository extends JpaRepository<PartSupersession, Long> {
    Optional<PartSupersession> findBySupersededPartNumber(String partNumber);
    List<PartSupersession> findByCurrentPart(Part part);
    boolean existsBySupersededPartNumber(String partNumber);
}
