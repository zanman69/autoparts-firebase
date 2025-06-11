package com.example.vaadindashboard.service;

import com.example.vaadindashboard.exception.ResourceAlreadyExistsException;
import com.example.vaadindashboard.exception.ResourceNotFoundException;
import com.example.vaadindashboard.model.Part;
import com.example.vaadindashboard.model.Supplier;
import com.example.vaadindashboard.model.SupplierPart;
import com.example.vaadindashboard.repository.SupplierPartRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupplierPartServiceTest {

    @Mock
    private SupplierPartRepository supplierPartRepository;
    
    @Mock
    private PartService partService;
    
    @Mock
    private SupplierService supplierService;
    
    @InjectMocks
    private SupplierPartService supplierPartService;
    
    private Supplier testSupplier;
    private Part testPart;
    private SupplierPart testSupplierPart;
    private final Long TEST_SUPPLIER_ID = 1L;
    private final Long TEST_PART_ID = 1L;
    private final Long TEST_SUPPLIER_PART_ID = 1L;
    private final String TEST_SUPPLIER_NAME = "Test Supplier";
    private final String TEST_PART_NUMBER = "TEST-123";
    private final String TEST_SUPPLIER_PART_NUMBER = "SUP-123";

    @BeforeEach
    void setUp() {
        // Setup test supplier
        testSupplier = new Supplier();
        testSupplier.setId(TEST_SUPPLIER_ID);
        testSupplier.setName(TEST_SUPPLIER_NAME);
        
        // Setup test part
        testPart = new Part();
        testPart.setId(TEST_PART_ID);
        testPart.setPartNumber(TEST_PART_NUMBER);
        
        // Setup test supplier-part relationship
        testSupplierPart = new SupplierPart();
        testSupplierPart.setId(TEST_SUPPLIER_PART_ID);
        testSupplierPart.setSupplier(testSupplier);
        testSupplierPart.setPart(testPart);
        testSupplierPart.setSupplierPartNumber(TEST_SUPPLIER_PART_NUMBER);
        testSupplierPart.setPrice(new BigDecimal("9.99"));
        testSupplierPart.setLeadTimeDays(5);
        testSupplierPart.setPrimarySupplier(true);
    }

    @Test
    void create_ShouldCreateNewSupplierPart() {
        // Given
        when(supplierService.findById(TEST_SUPPLIER_ID)).thenReturn(Optional.of(testSupplier));
        when(partService.findById(TEST_PART_ID)).thenReturn(Optional.of(testPart));
        when(supplierPartRepository.existsBySupplierAndPart(testSupplier, testPart)).thenReturn(false);
        when(supplierPartRepository.countByPart(testPart)).thenReturn(0L);
        when(supplierPartRepository.save(any(SupplierPart.class))).thenReturn(testSupplierPart);
        
        // When
        SupplierPart created = supplierPartService.create(testSupplierPart);
        
        // Then
        assertNotNull(created);
        assertEquals(TEST_SUPPLIER_PART_NUMBER, created.getSupplierPartNumber());
        assertTrue(created.isPrimarySupplier());
        verify(supplierPartRepository, times(1)).save(testSupplierPart);
    }

    @Test
    void create_ShouldThrowException_WhenRelationshipExists() {
        // Given
        when(supplierService.findById(TEST_SUPPLIER_ID)).thenReturn(Optional.of(testSupplier));
        when(partService.findById(TEST_PART_ID)).thenReturn(Optional.of(testPart));
        when(supplierPartRepository.existsBySupplierAndPart(testSupplier, testPart)).thenReturn(true);
        
        // When/Then
        assertThrows(ResourceAlreadyExistsException.class, 
            () -> supplierPartService.create(testSupplierPart));
        verify(supplierPartRepository, never()).save(any(SupplierPart.class));
    }

    @Test
    void setPrimarySupplier_ShouldUpdatePrimarySupplier() {
        // Given
        SupplierPart existingPrimary = new SupplierPart();
        existingPrimary.setId(2L);
        existingPrimary.setSupplier(new Supplier());
        existingPrimary.setPart(testPart);
        existingPrimary.setPrimarySupplier(true);
        
        when(supplierPartRepository.findById(TEST_SUPPLIER_PART_ID)).thenReturn(Optional.of(testSupplierPart));
        when(supplierPartRepository.findByPartAndPrimarySupplierTrue(testPart))
            .thenReturn(Optional.of(existingPrimary));
        when(supplierPartRepository.save(any(SupplierPart.class))).thenReturn(testSupplierPart);
        
        // When
        SupplierPart result = supplierPartService.setPrimarySupplier(TEST_SUPPLIER_PART_ID);
        
        // Then
        assertTrue(result.isPrimarySupplier());
        verify(supplierPartRepository, times(1)).save(testSupplierPart);
        verify(supplierPartRepository, times(1)).save(existingPrimary);
    }

    @Test
    void deleteById_ShouldDeleteAndSetNewPrimary() {
        // Given
        SupplierPart otherSupplierPart = new SupplierPart();
        otherSupplierPart.setId(2L);
        otherSupplierPart.setSupplier(new Supplier());
        otherSupplierPart.setPart(testPart);
        otherSupplierPart.setPrimarySupplier(false);
        
        when(supplierPartRepository.findById(TEST_SUPPLIER_PART_ID)).thenReturn(Optional.of(testSupplierPart));
        when(supplierPartRepository.findFirstByPartOrderById(testPart)).thenReturn(Optional.of(otherSupplierPart));
        
        // When
        supplierPartService.deleteById(TEST_SUPPLIER_PART_ID);
        
        // Then
        verify(supplierPartRepository, times(1)).delete(testSupplierPart);
        assertTrue(otherSupplierPart.isPrimarySupplier(), "Should set a new primary supplier");
    }

    @Test
    void updatePrice_ShouldUpdatePrice() {
        // Given
        BigDecimal newPrice = new BigDecimal("14.99");
        when(supplierPartRepository.findById(TEST_SUPPLIER_PART_ID)).thenReturn(Optional.of(testSupplierPart));
        when(supplierPartRepository.save(testSupplierPart)).thenReturn(testSupplierPart);
        
        // When
        SupplierPart updated = supplierPartService.updatePrice(TEST_SUPPLIER_PART_ID, newPrice);
        
        // Then
        assertEquals(0, newPrice.compareTo(updated.getPrice()));
        verify(supplierPartRepository, times(1)).save(testSupplierPart);
    }

    @Test
    void updateLeadTime_ShouldUpdateLeadTime() {
        // Given
        Integer newLeadTime = 7;
        when(supplierPartRepository.findById(TEST_SUPPLIER_PART_ID)).thenReturn(Optional.of(testSupplierPart));
        when(supplierPartRepository.save(testSupplierPart)).thenReturn(testSupplierPart);
        
        // When
        SupplierPart updated = supplierPartService.updateLeadTime(TEST_SUPPLIER_PART_ID, newLeadTime);
        
        // Then
        assertEquals(newLeadTime, updated.getLeadTimeDays());
        verify(supplierPartRepository, times(1)).save(testSupplierPart);
    }

    @Test
    void findByPart_ShouldReturnSupplierParts() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<SupplierPart> expectedPage = new PageImpl<>(List.of(testSupplierPart));
        when(supplierPartRepository.findByPart(testPart, pageable)).thenReturn(expectedPage);
        
        // When
        Page<SupplierPart> result = supplierPartService.findByPart(testPart, pageable);
        
        // Then
        assertEquals(1, result.getTotalElements());
        assertEquals(TEST_SUPPLIER_PART_ID, result.getContent().get(0).getId());
    }

    @Test
    void findBySupplier_ShouldReturnSupplierParts() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<SupplierPart> expectedPage = new PageImpl<>(List.of(testSupplierPart));
        when(supplierPartRepository.findBySupplier(testSupplier, pageable)).thenReturn(expectedPage);
        
        // When
        Page<SupplierPart> result = supplierPartService.findBySupplier(testSupplier, pageable);
        
        // Then
        assertEquals(1, result.getTotalElements());
        assertEquals(TEST_SUPPLIER_PART_ID, result.getContent().get(0).getId());
    }
}
