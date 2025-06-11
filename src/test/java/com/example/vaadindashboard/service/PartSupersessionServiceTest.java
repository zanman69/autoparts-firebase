package com.example.vaadindashboard.service;

import com.example.vaadindashboard.exception.ResourceAlreadyExistsException;
import com.example.vaadindashboard.exception.ResourceNotFoundException;
import com.example.vaadindashboard.model.Part;
import com.example.vaadindashboard.model.PartSupersession;
import com.example.vaadindashboard.repository.PartSupersessionRepository;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PartSupersessionServiceTest {

    @Mock
    private PartSupersessionRepository partSupersessionRepository;
    
    @Mock
    private PartService partService;
    
    @InjectMocks
    private PartSupersessionService partSupersessionService;
    
    private Part testPart;
    private Part supersededPart;
    private Part anotherPart;
    private PartSupersession testSupersession;
    
    private static final Long TEST_PART_ID = 1L;
    private static final Long SUPER_PART_ID = 2L;
    private static final Long ANOTHER_PART_ID = 3L;
    private static final String TEST_PART_NUMBER = "TEST-123";
    private static final String SUPER_PART_NUMBER = "SUPER-456";
    private static final String REASON = "Part was redesigned";

    @BeforeEach
    void setUp() {
        // Setup test part
        testPart = new Part();
        testPart.setId(TEST_PART_ID);
        testPart.setPartNumber(TEST_PART_NUMBER);
        
        // Setup superseded part
        supersededPart = new Part();
        supersededPart.setId(SUPER_PART_ID);
        supersededPart.setPartNumber(SUPER_PART_NUMBER);
        
        // Setup another part
        anotherPart = new Part();
        anotherPart.setId(ANOTHER_PART_ID);
        anotherPart.setPartNumber("ANOTHER-789");
        
        // Setup test supersession
        testSupersession = new PartSupersession();
        testSupersession.setId(1L);
        testSupersession.setPart(testPart);
        testSupersession.setSupersededPart(supersededPart);
        testSupersession.setReason(REASON);
        testSupersession.setEffectiveDate(LocalDateTime.now());
    }

    @Test
    void create_ShouldCreateNewSupersession() {
        // Given
        when(partService.findById(TEST_PART_ID)).thenReturn(Optional.of(testPart));
        when(partService.findById(SUPER_PART_ID)).thenReturn(Optional.of(supersededPart));
        when(partSupersessionRepository.existsByPartAndSupersededPart(testPart, supersededPart)).thenReturn(false);
        when(partSupersessionRepository.save(any(PartSupersession.class))).thenReturn(testSupersession);
        
        // When
        PartSupersession created = partSupersessionService.create(testSupersession);
        
        // Then
        assertNotNull(created);
        assertEquals(TEST_PART_ID, created.getPart().getId());
        assertEquals(SUPER_PART_ID, created.getSupersededPart().getId());
        assertEquals(REASON, created.getReason());
        verify(partSupersessionRepository, times(1)).save(any(PartSupersession.class));
    }

    @Test
    void create_ShouldThrowException_WhenPartsAreTheSame() {
        // Given
        testSupersession.setSupersededPart(testPart);
        
        // When/Then
        assertThrows(IllegalArgumentException.class, 
            () -> partSupersessionService.create(testSupersession));
        verify(partSupersessionRepository, never()).save(any(PartSupersession.class));
    }

    @Test
    void create_ShouldThrowException_WhenSupersessionExists() {
        // Given
        when(partService.findById(TEST_PART_ID)).thenReturn(Optional.of(testPart));
        when(partService.findById(SUPER_PART_ID)).thenReturn(Optional.of(supersededPart));
        when(partSupersessionRepository.existsByPartAndSupersededPart(testPart, supersededPart)).thenReturn(true);
        
        // When/Then
        assertThrows(ResourceAlreadyExistsException.class, 
            () -> partSupersessionService.create(testSupersession));
        verify(partSupersessionRepository, never()).save(any(PartSupersession.class));
    }

    @Test
    void update_ShouldUpdateSupersession() {
        // Given
        String updatedReason = "Updated reason";
        LocalDateTime newEffectiveDate = LocalDateTime.now().plusDays(1);
        
        PartSupersession updated = new PartSupersession();
        updated.setId(testSupersession.getId());
        updated.setReason(updatedReason);
        updated.setEffectiveDate(newEffectiveDate);
        
        when(partSupersessionRepository.findById(testSupersession.getId()))
            .thenReturn(Optional.of(testSupersession));
        when(partSupersessionRepository.save(any(PartSupersession.class)))
            .thenReturn(updated);
        
        // When
        PartSupersession result = partSupersessionService.update(updated);
        
        // Then
        assertNotNull(result);
        assertEquals(updatedReason, result.getReason());
        assertEquals(newEffectiveDate, result.getEffectiveDate());
        assertNotNull(result.getUpdatedAt());
    }

    @Test
    void deleteById_ShouldDeleteSupersession() {
        // Given
        when(partSupersessionRepository.findById(testSupersession.getId()))
            .thenReturn(Optional.of(testSupersession));
        doNothing().when(partSupersessionRepository).delete(testSupersession);
        
        // When
        partSupersessionService.deleteById(testSupersession.getId());
        
        // Then
        verify(partSupersessionRepository, times(1)).delete(testSupersession);
    }

    @Test
    void isPartSuperseded_ShouldReturnTrue_WhenPartIsSuperseded() {
        // Given
        when(partSupersessionRepository.existsBySupersededPart(supersededPart)).thenReturn(true);
        
        // When
        boolean isSuperseded = partSupersessionService.isPartSuperseded(supersededPart);
        
        // Then
        assertTrue(isSuperseded);
    }

    @Test
    void getCurrentReplacement_ShouldReturnReplacement_WhenExists() {
        // Given
        when(partSupersessionRepository.findBySupersededPart(supersededPart))
            .thenReturn(List.of(testSupersession));
        
        // When
        Optional<Part> replacement = partSupersessionService.getCurrentReplacement(supersededPart);
        
        // Then
        assertTrue(replacement.isPresent());
        assertEquals(TEST_PART_ID, replacement.get().getId());
    }

    @Test
    void getAllSupersededParts_ShouldReturnSupersededParts() {
        // Given
        when(partSupersessionRepository.findByPart(testPart))
            .thenReturn(List.of(testSupersession));
        
        // When
        List<Part> supersededParts = partSupersessionService.getAllSupersededParts(testPart);
        
        // Then
        assertEquals(1, supersededParts.size());
        assertEquals(SUPER_PART_ID, supersededParts.get(0).getId());
    }

    @Test
    void create_ShouldSaveNewSupersession_WhenValidInput() {
        // Given
        when(partService.findById(TEST_PART_ID)).thenReturn(Optional.of(testPart));
        when(partService.findById(SUPER_PART_ID)).thenReturn(Optional.of(supersededPart));
        when(partSupersessionRepository.existsByPartAndSupersededPart(testPart, supersededPart)).thenReturn(false);
        when(partSupersessionRepository.save(any(PartSupersession.class))).thenAnswer(invocation -> {
            PartSupersession saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });
        
        // When
        PartSupersession created = partSupersessionService.create(testSupersession);
        
        // Then
        assertNotNull(created.getId(), "Should set ID on created entity");
        assertEquals(testPart, created.getPart(), "Should set correct part");
        assertEquals(supersededPart, created.getSupersededPart(), "Should set correct superseded part");
        verify(partSupersessionRepository).save(testSupersession);
    }
    
    @Test
    void create_ShouldThrowException_WhenPartNotFound() {
        // Given
        when(partService.findById(TEST_PART_ID)).thenReturn(Optional.empty());
        
        // When/Then
        assertThrows(ResourceNotFoundException.class, 
            () -> partSupersessionService.create(testSupersession),
            "Should throw exception when part not found");
    }
    
    @Test
    void create_ShouldThrowException_WhenSupersededPartNotFound() {
        // Given
        when(partService.findById(TEST_PART_ID)).thenReturn(Optional.of(testPart));
        when(partService.findById(SUPER_PART_ID)).thenReturn(Optional.empty());
        
        // When/Then
        assertThrows(ResourceNotFoundException.class, 
            () -> partSupersessionService.create(testSupersession),
            "Should throw exception when superseded part not found");
    }
    
    @Test
    void create_ShouldThrowException_WhenSelfSupersession() {
        // Given
        testSupersession.setPart(testPart);
        testSupersession.setSupersededPart(testPart);
        
        // When/Then
        assertThrows(IllegalArgumentException.class, 
            () -> partSupersessionService.create(testSupersession),
            "Should prevent a part from superseding itself");
    }
    
    @Test
    void update_ShouldUpdateExistingSupersession() {
        // Given
        PartSupersession existing = new PartSupersession();
        existing.setId(1L);
        existing.setPart(testPart);
        existing.setSupersededPart(supersededPart);
        existing.setReason("Old reason");
        
        when(partSupersessionRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(partSupersessionRepository.save(any(PartSupersession.class))).thenReturn(existing);
        
        PartSupersession update = new PartSupersession();
        update.setId(1L);
        update.setReason("Updated reason");
        update.setEffectiveDate(LocalDateTime.now().plusDays(1));
        
        // When
        PartSupersession updated = partSupersessionService.update(update);
        
        // Then
        assertEquals("Updated reason", updated.getReason(), "Should update the reason");
        assertNotNull(updated.getUpdatedAt(), "Should set updated timestamp");
        verify(partSupersessionRepository).save(existing);
    }
    
    @Test
    void deleteById_ShouldDeleteExistingSupersession() {
        // Given
        when(partSupersessionRepository.findById(1L)).thenReturn(Optional.of(testSupersession));
        
        // When
        partSupersessionService.deleteById(1L);
        
        // Then
        verify(partSupersessionRepository).delete(testSupersession);
    }
    
    @Test
    void findAll_ShouldReturnPageOfSupersessions() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<PartSupersession> expectedPage = new PageImpl<>(List.of(testSupersession), pageable, 1);
        when(partSupersessionRepository.findAll(pageable)).thenReturn(expectedPage);
        
        // When
        Page<PartSupersession> result = partSupersessionService.findAll(pageable);
        
        // Then
        assertEquals(1, result.getTotalElements(), "Should return one supersession");
        assertEquals(testSupersession, result.getContent().get(0), "Should return the test supersession");
    }
    
    @Test
    void findByPart_ShouldReturnPageOfSupersessions() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<PartSupersession> expectedPage = new PageImpl<>(List.of(testSupersession), pageable, 1);
        when(partSupersessionRepository.findByPart(testPart, pageable)).thenReturn(expectedPage);
        
        // When
        Page<PartSupersession> result = partSupersessionService.findByPart(testPart, pageable);
        
        // Then
        assertEquals(1, result.getTotalElements(), "Should return one supersession");
        assertEquals(testSupersession, result.getContent().get(0), "Should return the test supersession");
    }
    
    @Test
    void findBySupersededPart_ShouldReturnPageOfSupersessions() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<PartSupersession> expectedPage = new PageImpl<>(List.of(testSupersession), pageable, 1);
        when(partSupersessionRepository.findBySupersededPart(supersededPart, pageable)).thenReturn(expectedPage);
        
        // When
        Page<PartSupersession> result = partSupersessionService.findBySupersededPart(supersededPart, pageable);
        
        // Then
        assertEquals(1, result.getTotalElements(), "Should return one supersession");
        assertEquals(testSupersession, result.getContent().get(0), "Should return the test supersession");
    }
    
    @Test
    void searchSupersessions_ShouldReturnMatchingSupersessions() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<PartSupersession> expectedPage = new PageImpl<>(List.of(testSupersession), pageable, 1);
        when(partSupersessionRepository.search(TEST_PART_ID, SUPER_PART_ID, pageable))
            .thenReturn(expectedPage);
        
        // When
        Page<PartSupersession> result = partSupersessionService.searchSupersessions(
            TEST_PART_ID, SUPER_PART_ID, pageable);
        
        // Then
        assertEquals(1, result.getTotalElements(), "Should return one matching supersession");
        assertEquals(testSupersession, result.getContent().get(0), "Should return the test supersession");
    }
    
    @Test
    void createsCircularReference_ShouldReturnTrue_WhenDirectCircularReferenceExists() {
        // Given - A -> B exists, and we're trying to create B -> A
        when(partSupersessionRepository.existsByPartAndSupersededPart(supersededPart, testPart))
            .thenReturn(true);
        
        // When
        boolean createsCircular = partSupersessionService.createsCircularReference(testPart, supersededPart);
        
        // Then
        assertTrue(createsCircular, "Should detect direct circular reference");
    }
    
    @Test
    void createsCircularReference_ShouldReturnTrue_WhenIndirectCircularReferenceExists() {
        // Given - A -> B -> C exists, and we're trying to create C -> A
        Part partC = new Part();
        partC.setId(4L);
        
        // A -> B
        when(partSupersessionRepository.findByPart(testPart))
            .thenReturn(List.of(createSupersession(testPart, supersededPart)));
        
        // B -> C
        when(partSupersessionRepository.findByPart(supersededPart))
            .thenReturn(List.of(createSupersession(supersededPart, partC)));
        
        // When trying to create C -> A
        boolean createsCircular = partSupersessionService.createsCircularReference(partC, testPart);
        
        // Then
        assertTrue(createsCircular, "Should detect indirect circular reference");
    }
    
    @Test
    void createsCircularReference_ShouldReturnFalse_WhenNoCircularReference() {
        // Given - No existing relationships
        when(partSupersessionRepository.findByPart(any(Part.class))).thenReturn(List.of());
        when(partSupersessionRepository.existsByPartAndSupersededPart(any(), any())).thenReturn(false);
        
        // When
        boolean createsCircular = partSupersessionService.createsCircularReference(testPart, supersededPart);
        
        // Then
        assertFalse(createsCircular, "Should not detect circular reference when none exists");
    }
    
    @Test
    void create_ShouldThrowException_WhenCircularReferenceWouldBeCreated() {
        // Given - A -> B exists
        when(partService.findById(TEST_PART_ID)).thenReturn(Optional.of(testPart));
        when(partService.findById(SUPER_PART_ID)).thenReturn(Optional.of(supersededPart));
        
        // And we're trying to create B -> A which would create a circle
        when(partSupersessionRepository.existsByPartAndSupersededPart(supersededPart, testPart)).thenReturn(true);
        
        // When/Then
        assertThrows(IllegalStateException.class, 
            () -> partSupersessionService.create(createSupersession(supersededPart, testPart)),
            "Should prevent creating circular references");
    }
    
    @Test
    void getCurrentReplacement_ShouldReturnEmpty_WhenNoReplacementExists() {
        // Given
        when(partSupersessionRepository.findBySupersededPart(supersededPart)).thenReturn(List.of());
        
        // When
        Optional<Part> replacement = partSupersessionService.getCurrentReplacement(supersededPart);
        
        // Then
        assertTrue(replacement.isEmpty(), "Should return empty when no replacement exists");
    }
    
    @Test
    void isPartSuperseded_ShouldReturnFalse_WhenPartIsNotSuperseded() {
        // Given
        when(partSupersessionRepository.existsBySupersededPart(supersededPart)).thenReturn(false);
        
        // When
        boolean isSuperseded = partSupersessionService.isPartSuperseded(supersededPart);
        
        // Then
        assertFalse(isSuperseded, "Should return false when part is not superseded");
    }
    
    @Test
    void deleteById_ShouldThrowException_WhenSupersessionNotFound() {
        // Given
        when(partSupersessionRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When/Then
        assertThrows(ResourceNotFoundException.class, 
            () -> partSupersessionService.deleteById(999L),
            "Should throw exception when supersession not found");
    }
    
    @Test
    void update_ShouldThrowException_WhenSupersessionNotFound() {
        // Given
        when(partSupersessionRepository.findById(999L)).thenReturn(Optional.empty());
        
        PartSupersession nonExistent = new PartSupersession();
        nonExistent.setId(999L);
        
        // When/Then
        assertThrows(ResourceNotFoundException.class, 
            () -> partSupersessionService.update(nonExistent),
            "Should throw exception when updating non-existent supersession");
    }
    
    // Helper method to create a supersession
    private PartSupersession createSupersession(Part part, Part supersededPart) {
        PartSupersession supersession = new PartSupersession();
        supersession.setPart(part);
        supersession.setSupersededPart(supersededPart);
        supersession.setReason("Test reason");
        return supersession;
    }
}
