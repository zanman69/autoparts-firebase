package com.example.vaadindashboard.service;

import com.example.vaadindashboard.exception.ResourceNotFoundException;
import com.example.vaadindashboard.model.Part;
import com.example.vaadindashboard.repository.PartRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PartServiceTest {

    @Mock
    private PartRepository partRepository;

    @InjectMocks
    private PartService partService;

    private Part testPart;
    private final Long TEST_PART_ID = 1L;
    private final String TEST_PART_NUMBER = "TEST-123";

    @BeforeEach
    void setUp() {
        testPart = new Part();
        testPart.setId(TEST_PART_ID);
        testPart.setPartNumber(TEST_PART_NUMBER);
        testPart.setDescription("Test Part Description");
        testPart.setPrice(new BigDecimal("9.99"));
        testPart.setQuantityInStock(10);
        testPart.setActive(true);
        testPart.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void findById_ShouldReturnPart_WhenPartExists() {
        when(partRepository.findById(TEST_PART_ID)).thenReturn(Optional.of(testPart));
        
        Part found = partService.findById(TEST_PART_ID);
        
        assertNotNull(found);
        assertEquals(TEST_PART_NUMBER, found.getPartNumber());
        verify(partRepository, times(1)).findById(TEST_PART_ID);
    }
    
    @Test
    void findById_ShouldThrowException_WhenPartNotFound() {
        when(partRepository.findById(TEST_PART_ID)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> partService.findById(TEST_PART_ID));
        verify(partRepository, times(1)).findById(TEST_PART_ID);
    }

    @Test
    void save_ShouldSetTimestamps_WhenCreatingNewPart() {
        testPart.setId(null); // New part
        when(partRepository.save(any(Part.class))).thenReturn(testPart);
        
        Part savedPart = partService.save(testPart);
        
        assertNotNull(savedPart.getCreatedAt());
        assertNull(savedPart.getUpdatedAt());
        verify(partRepository, times(1)).save(testPart);
    }

    @Test
    void save_ShouldSetUpdatedAt_WhenUpdatingPart() {
        when(partRepository.save(any(Part.class))).thenReturn(testPart);
        
        Part updatedPart = partService.save(testPart);
        
        assertNotNull(updatedPart.getUpdatedAt());
        verify(partRepository, times(1)).save(testPart);
    }

    @Test
    void deleteById_ShouldDeletePart_WhenPartExists() {
        when(partRepository.findById(TEST_PART_ID)).thenReturn(Optional.of(testPart));
        doNothing().when(partRepository).delete(testPart);
        
        partService.deleteById(TEST_PART_ID);
        
        verify(partRepository, times(1)).delete(testPart);
    }

    @Test
    void deleteById_ShouldThrowException_WhenPartNotFound() {
        when(partRepository.findById(TEST_PART_ID)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> partService.deleteById(TEST_PART_ID));
        verify(partRepository, never()).delete(any(Part.class));
    }

    @Test
    void updateStockQuantity_ShouldUpdateQuantity_WhenSufficientStock() {
        int initialQuantity = testPart.getQuantityInStock();
        int change = 5;
        
        when(partRepository.findById(TEST_PART_ID)).thenReturn(Optional.of(testPart));
        when(partRepository.save(any(Part.class))).thenReturn(testPart);
        
        Part updated = partService.updateStockQuantity(TEST_PART_ID, change);
        
        assertEquals(initialQuantity + change, updated.getQuantityInStock());
        verify(partRepository, times(1)).save(testPart);
    }

    @Test
    void updateStockQuantity_ShouldThrowException_WhenInsufficientStock() {
        int change = -20; // More than available
        
        when(partRepository.findById(TEST_PART_ID)).thenReturn(Optional.of(testPart));
        
        assertThrows(IllegalStateException.class, 
            () -> partService.updateStockQuantity(TEST_PART_ID, change));
        verify(partRepository, never()).save(any(Part.class));
    }

    @Test
    void toggleActiveStatus_ShouldToggleActiveStatus() {
        boolean initialStatus = testPart.isActive();
        
        when(partRepository.findById(TEST_PART_ID)).thenReturn(Optional.of(testPart));
        when(partRepository.save(any(Part.class))).thenReturn(testPart);
        
        Part toggled = partService.toggleActiveStatus(TEST_PART_ID);
        
        assertEquals(!initialStatus, toggled.isActive());
        verify(partRepository, times(1)).save(testPart);
    }

    @Test
    void search_ShouldReturnMatchingParts() {
        String keyword = "test";
        Pageable pageable = PageRequest.of(0, 10);
        Page<Part> page = new PageImpl<>(List.of(testPart));
        
        when(partRepository.search(keyword, pageable)).thenReturn(page);
        
        Page<Part> result = partService.search(keyword, pageable);
        
        assertEquals(1, result.getTotalElements());
        assertEquals(TEST_PART_NUMBER, result.getContent().get(0).getPartNumber());
    }
    
    @Test
    void search_ShouldReturnAll_WhenKeywordIsEmpty() {
        String keyword = "   ";
        Pageable pageable = PageRequest.of(0, 10);
        Page<Part> page = new PageImpl<>(List.of(testPart));
        
        when(partRepository.findAll(pageable)).thenReturn(page);
        
        Page<Part> result = partService.search(keyword, pageable);
        
        assertEquals(1, result.getTotalElements());
        verify(partRepository, times(1)).findAll(pageable);
        verify(partRepository, never()).search(anyString(), any());
    }

    @Test
    void updatePrice_ShouldUpdatePrice() {
        BigDecimal newPrice = new BigDecimal("19.99");
        
        when(partRepository.findById(TEST_PART_ID)).thenReturn(Optional.of(testPart));
        when(partRepository.save(any(Part.class))).thenReturn(testPart);
        
        Part updated = partService.updatePrice(TEST_PART_ID, newPrice);
        
        assertEquals(0, newPrice.compareTo(updated.getPrice()));
        assertNotNull(updated.getUpdatedAt());
        verify(partRepository, times(1)).save(testPart);
    }
}
