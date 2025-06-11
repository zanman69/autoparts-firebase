package com.example.vaadindashboard.service;

import com.example.vaadindashboard.exception.ResourceNotFoundException;
import com.example.vaadindashboard.model.Supplier;
import com.example.vaadindashboard.repository.SupplierRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupplierServiceTest {

    @Mock
    private SupplierRepository supplierRepository;

    @InjectMocks
    private SupplierService supplierService;

    private Supplier testSupplier;
    private final Long TEST_SUPPLIER_ID = 1L;
    private final String TEST_SUPPLIER_NAME = "Test Supplier";

    @BeforeEach
    void setUp() {
        testSupplier = new Supplier();
        testSupplier.setId(TEST_SUPPLIER_ID);
        testSupplier.setName(TEST_SUPPLIER_NAME);
        testSupplier.setContactEmail("test@example.com");
        testSupplier.setContactPhone("123-456-7890");
        testSupplier.setWebsite("https://example.com");
        testSupplier.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void findById_ShouldReturnSupplier_WhenSupplierExists() {
        when(supplierRepository.findById(TEST_SUPPLIER_ID)).thenReturn(Optional.of(testSupplier));
        
        Optional<Supplier> found = supplierService.findById(TEST_SUPPLIER_ID);
        
        assertTrue(found.isPresent());
        assertEquals(TEST_SUPPLIER_NAME, found.get().getName());
        verify(supplierRepository, times(1)).findById(TEST_SUPPLIER_ID);
    }

    @Test
    void save_ShouldSetTimestamps_WhenCreatingNewSupplier() {
        testSupplier.setId(null); // New supplier
        when(supplierRepository.save(any(Supplier.class))).thenReturn(testSupplier);
        
        Supplier savedSupplier = supplierService.save(testSupplier);
        
        assertNotNull(savedSupplier.getCreatedAt());
        assertNull(savedSupplier.getUpdatedAt());
        verify(supplierRepository, times(1)).save(testSupplier);
    }

    @Test
    void save_ShouldSetUpdatedAt_WhenUpdatingSupplier() {
        when(supplierRepository.save(any(Supplier.class))).thenReturn(testSupplier);
        
        Supplier updatedSupplier = supplierService.save(testSupplier);
        
        assertNotNull(updatedSupplier.getUpdatedAt());
        verify(supplierRepository, times(1)).save(testSupplier);
    }

    @Test
    void deleteById_ShouldDeleteSupplier_WhenNoAssociatedParts() {
        when(supplierRepository.findById(TEST_SUPPLIER_ID)).thenReturn(Optional.of(testSupplier));
        doNothing().when(supplierRepository).delete(testSupplier);
        
        supplierService.deleteById(TEST_SUPPLIER_ID);
        
        verify(supplierRepository, times(1)).delete(testSupplier);
    }

    @Test
    void deleteById_ShouldThrowException_WhenSupplierNotFound() {
        when(supplierRepository.findById(TEST_SUPPLIER_ID)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> supplierService.deleteById(TEST_SUPPLIER_ID));
        verify(supplierRepository, never()).delete(any(Supplier.class));
    }

    @Test
    void search_ShouldReturnMatchingSuppliers() {
        String keyword = "test";
        Pageable pageable = PageRequest.of(0, 10);
        Page<Supplier> page = new PageImpl<>(List.of(testSupplier));
        
        when(supplierRepository.findByNameContainingIgnoreCase(keyword, pageable)).thenReturn(page);
        
        Page<Supplier> result = supplierService.search(keyword, pageable);
        
        assertEquals(1, result.getTotalElements());
        assertEquals(TEST_SUPPLIER_NAME, result.getContent().get(0).getName());
    }

    @Test
    void updateContactInfo_ShouldUpdateContactDetails() {
        String newEmail = "new@example.com";
        String newPhone = "987-654-3210";
        String newWebsite = "https://new-example.com";
        
        when(supplierRepository.findById(TEST_SUPPLIER_ID)).thenReturn(Optional.of(testSupplier));
        when(supplierRepository.save(any(Supplier.class))).thenReturn(testSupplier);
        
        Supplier updated = supplierService.updateContactInfo(TEST_SUPPLIER_ID, newEmail, newPhone, newWebsite);
        
        assertEquals(newEmail, updated.getContactEmail());
        assertEquals(newPhone, updated.getContactPhone());
        assertEquals(newWebsite, updated.getWebsite());
        assertNotNull(updated.getUpdatedAt());
        verify(supplierRepository, times(1)).save(testSupplier);
    }

    @Test
    void supplierNameExists_ShouldReturnTrue_WhenNameExists() {
        String existingName = "Existing Supplier";
        when(supplierRepository.existsByName(existingName)).thenReturn(true);
        
        boolean exists = supplierService.supplierNameExists(existingName);
        
        assertTrue(exists);
        verify(supplierRepository, times(1)).existsByName(existingName);
    }
}
