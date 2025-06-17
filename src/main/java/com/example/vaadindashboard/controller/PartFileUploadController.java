package com.example.vaadindashboard.controller;

import com.example.vaadindashboard.model.Part;
import com.example.vaadindashboard.service.PartService;
import com.example.vaadindashboard.util.ExcelHelperNew;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/parts/upload")
public class PartFileUploadController {

    private static final Logger logger = LoggerFactory.getLogger(PartFileUploadController.class);
    
    private final PartService partService;

    @Autowired
    public PartFileUploadController(PartService partService) {
        this.partService = partService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> uploadFile(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        
        if (file == null || file.isEmpty()) {
            response.put("message", "Please select a file to upload");
            return ResponseEntity.badRequest().body(response);
        }

        if (!ExcelHelperNew.TYPE.equals(file.getContentType())) {
            response.put("message", "Please upload a valid Excel file (xlsx)");
            return ResponseEntity.badRequest().body(response);
        }

        try {
            logger.info("Processing file upload: {}", file.getOriginalFilename());
            
            // Parse Excel file
            List<Part> parts = ExcelHelperNew.excelToParts(file.getInputStream());
            
            if (parts.isEmpty()) {
                response.put("message", "The uploaded file is empty or contains no valid data");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Save parts
            List<Part> savedParts = partService.saveAll(parts);
            
            response.put("message", "Successfully uploaded and processed " + savedParts.size() + " parts");
            response.put("processedCount", savedParts.size());
            response.put("fileName", file.getOriginalFilename());
            
            logger.info("Successfully processed {} parts from file: {}", savedParts.size(), file.getOriginalFilename());
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            logger.error("Validation error processing file: " + file.getOriginalFilename(), e);
            response.put("message", "Error processing file: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
            
        } catch (Exception e) {
            logger.error("Error processing file: " + file.getOriginalFilename(), e);
            response.put("message", "Failed to process file: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    @GetMapping("/template")
    public ResponseEntity<byte[]> downloadTemplate() {
        try {
            // Create a sample part for the template
            Part sample = new Part();
            sample.setPartNumber("EXAMPLE-001");
            sample.setName("Example Part");
            sample.setDescription("Sample part for template");
            sample.setCategory("Example Category");
            sample.setActive(true);
            sample.setPrice(new BigDecimal("9.99"));
            sample.setQuantityInStock(100);
            
            // Convert to Excel
            byte[] excelBytes = ExcelHelperNew.partsToExcel(List.of(sample)).readAllBytes();
            
            return ResponseEntity.ok()
                .header("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .header("Content-Disposition", "attachment; filename=parts_import_template.xlsx")
                .body(excelBytes);
                
        } catch (Exception e) {
            logger.error("Error generating template", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
