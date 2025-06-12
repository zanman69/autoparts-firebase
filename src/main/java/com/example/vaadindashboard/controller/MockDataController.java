package com.example.vaadindashboard.controller;

import com.example.vaadindashboard.service.DummyDataService;
import com.example.vaadindashboard.service.PartService;
import com.example.vaadindashboard.service.PartSupersessionService;
import com.example.vaadindashboard.service.SupplierPartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/mock-data")
@RequiredArgsConstructor
public class MockDataController {

    private final DummyDataService dummyDataService;
    private final PartService partService;
    private final PartSupersessionService partSupersessionService;
    private final SupplierPartService supplierPartService;

    @PostMapping("/load-all")
    public ResponseEntity<String> loadAllMockData() {
        try {
            // Load parts
            dummyDataService.getDummyParts().forEach(part -> {
                try {
                    partService.create(part);
                } catch (Exception e) {
                    log.warn("Could not create part {}: {}", part.getPartNumber(), e.getMessage());
                }
            });

            // Load supplier parts
            dummyDataService.getDummySupplierParts().forEach(supplierPart -> {
                try {
                    supplierPartService.create(supplierPart);
                } catch (Exception e) {
                    log.warn("Could not create supplier part: {}", e.getMessage());
                }
            });

            // Load supersessions
            dummyDataService.getDummySupersessions().forEach(supersession -> {
                try {
                    partSupersessionService.create(supersession);
                } catch (Exception e) {
                    log.warn("Could not create supersession: {}", e.getMessage());
                }
            });

            return ResponseEntity.ok("Mock data loaded successfully");
        } catch (Exception e) {
            log.error("Error loading mock data: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body("Error loading mock data: " + e.getMessage());
        }
    }

    @PostMapping("/load-parts")
    public ResponseEntity<String> loadMockParts() {
        try {
            dummyDataService.getDummyParts().forEach(part -> {
                try {
                    partService.create(part);
                } catch (Exception e) {
                    log.warn("Could not create part {}: {}", part.getPartNumber(), e.getMessage());
                }
            });
            return ResponseEntity.ok("Mock parts loaded successfully");
        } catch (Exception e) {
            log.error("Error loading mock parts: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body("Error loading mock parts: " + e.getMessage());
        }
    }

    @PostMapping("/load-supplier-parts")
    public ResponseEntity<String> loadMockSupplierParts() {
        try {
            dummyDataService.getDummySupplierParts().forEach(supplierPart -> {
                try {
                    supplierPartService.create(supplierPart);
                } catch (Exception e) {
                    log.warn("Could not create supplier part: {}", e.getMessage());
                }
            });
            return ResponseEntity.ok("Mock supplier parts loaded successfully");
        } catch (Exception e) {
            log.error("Error loading mock supplier parts: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body("Error loading mock supplier parts: " + e.getMessage());
        }
    }

    @PostMapping("/load-supersessions")
    public ResponseEntity<String> loadMockSupersessions() {
        try {
            dummyDataService.getDummySupersessions().forEach(supersession -> {
                try {
                    partSupersessionService.create(supersession);
                } catch (Exception e) {
                    log.warn("Could not create supersession: {}", e.getMessage());
                }
            });
            return ResponseEntity.ok("Mock supersessions loaded successfully");
        } catch (Exception e) {
            log.error("Error loading mock supersessions: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body("Error loading mock supersessions: " + e.getMessage());
        }
    }
}
