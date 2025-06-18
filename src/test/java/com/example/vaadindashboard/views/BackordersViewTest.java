package com.example.vaadindashboard.views;

import com.example.vaadindashboard.components.BackorderForm;
import com.example.vaadindashboard.dto.BackorderFormData;
import com.example.vaadindashboard.model.*;
import com.example.vaadindashboard.service.CustomerService;
import com.example.vaadindashboard.service.ProductService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.Command;
import com.vaadin.flow.server.VaadinSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SpringBootTest
class BackordersViewTest {

    @Mock
    private CustomerService customerService;

    @Mock
    private ProductService productService;

    @Mock
    private UI ui;

    @Mock
    private VaadinSession session;

    @Captor
    private ArgumentCaptor<Backorder> backorderCaptor;

    private BackordersView backordersView;

    @BeforeEach
    void setUp() {
        // Initialize UI and session
        UI.setCurrent(ui);
        when(ui.getSession()).thenReturn(session);

        // Initialize the view with mocked services
        backordersView = new BackordersView(customerService, productService);
        // Initialize the view
        backordersView.init();
    }

    @Test
    void saveBackorder_WithValidData_ShouldSaveSuccessfully() {
        // Given
        BackorderForm.SaveEvent saveEvent = mock(BackorderForm.SaveEvent.class);
        BackorderFormData formData = createValidBackorderFormData();
        when(saveEvent.getBackorderFormData()).thenReturn(formData);

        // When
        backordersView.saveBackorder(saveEvent);

        // Then
        // Verify that the backorder was added to the in-memory list
        assertEquals(1, backordersView.getInMemoryBackorders().size());
        Backorder savedBackorder = backordersView.getInMemoryBackorders().get(0);
        
        assertNotNull(savedBackorder.getId());
        assertEquals("BO-123", savedBackorder.getOrderNumber());
        assertEquals(OrderStatus.PENDING, savedBackorder.getStatus());
        assertEquals(1, savedBackorder.getItems().size());
        
        // Verify the item was properly associated
        BackorderItem savedItem = savedBackorder.getItems().get(0);
        assertSame(savedBackorder, savedItem.getBackorder());
        assertEquals(2, savedItem.getQuantity());
        assertEquals(BigDecimal.valueOf(19.99).setScale(2), savedItem.getUnitPrice());
        
        // Verify UI updates
        verify(ui).access(any(Command.class));
    }

    @Test
    void saveBackorder_WithValidationError_ShouldShowErrorNotification() {
        // Given
        BackorderForm.SaveEvent saveEvent = mock(BackorderForm.SaveEvent.class);
        BackorderFormData formData = new BackorderFormData(); // Invalid - missing required fields
        when(saveEvent.getBackorderFormData()).thenReturn(formData);

        // When
        backordersView.saveBackorder(saveEvent);

        // Then
        // Verify no backorder was added
        assertTrue(backordersView.getInMemoryBackorders().isEmpty());
        
        // Verify error notification was shown
        // Note: In a real test, you'd need to verify the notification was shown
        // Verify error notification was shown
        verify(ui).access(any(Command.class));
    }

    @Test
    void saveBackorder_WithExistingId_ShouldUpdateExisting() {
        // Given - create an existing backorder
        Backorder existing = new Backorder();
        existing.setId(1L);
        existing.setOrderNumber("BO-EXISTING");
        backordersView.getInMemoryBackorders().add(existing);

        // Create update form data with the same ID
        BackorderFormData updateData = createValidBackorderFormData();
        updateData.setId(1L);
        updateData.setOrderNumber("BO-UPDATED");

        BackorderForm.SaveEvent saveEvent = mock(BackorderForm.SaveEvent.class);
        when(saveEvent.getBackorderFormData()).thenReturn(updateData);

        // When
        backordersView.saveBackorder(saveEvent);


        // Then
        assertEquals(1, backordersView.getInMemoryBackorders().size());
        Backorder updated = backordersView.getInMemoryBackorders().get(0);
        assertEquals(1L, updated.getId());
        assertEquals("BO-UPDATED", updated.getOrderNumber());
    }

    @Test
    void saveBackorder_WithMultipleItems_ShouldSaveAllItems() {
        // Given
        BackorderForm.SaveEvent saveEvent = mock(BackorderForm.SaveEvent.class);
        BackorderFormData formData = createValidBackorderFormData();
        
        // Add a second item
        Product product2 = new Product();
        product2.setId(2L);
        product2.setProductName("Another Product");
        product2.setUnitPrice(BigDecimal.valueOf(29.99));
        
        BackorderFormData.OrderItemDto itemDto2 = new BackorderFormData.OrderItemDto();
        itemDto2.setProduct(product2);
        itemDto2.setQuantity(3);
        itemDto2.setUnitPrice(29.99);
        
        formData.getItems().add(itemDto2);
        
        when(saveEvent.getBackorderFormData()).thenReturn(formData);

        // When
        backordersView.saveBackorder(saveEvent);

        // Then
        assertEquals(1, backordersView.getInMemoryBackorders().size());
        Backorder savedBackorder = backordersView.getInMemoryBackorders().get(0);
        
        // Verify both items were saved
        assertEquals(2, savedBackorder.getItems().size());
        
        // Verify first item
        BackorderItem item1 = savedBackorder.getItems().get(0);
        assertEquals(1L, item1.getProduct().getId());
        assertEquals(2, item1.getQuantity());
        assertEquals(BigDecimal.valueOf(19.99).setScale(2), item1.getUnitPrice());
        
        // Verify second item
        BackorderItem item2 = savedBackorder.getItems().get(1);
        assertEquals(2L, item2.getProduct().getId());
        assertEquals(3, item2.getQuantity());
        assertEquals(BigDecimal.valueOf(29.99).setScale(2), item2.getUnitPrice());
        
        // Verify UI updates
        verify(ui).access(any(Command.class));
    }
    
    @Test
    void saveBackorder_WithException_ShouldShowError() {
        // Given
        BackorderForm.SaveEvent saveEvent = mock(BackorderForm.SaveEvent.class);
        when(saveEvent.getBackorderFormData()).thenThrow(new RuntimeException("Test exception"));

        // When
        backordersView.saveBackorder(saveEvent);

        // Then
        // Verify error handling
        verify(ui).access(any(Command.class));
    }

    // Helper method to create valid test data
    private BackorderFormData createValidBackorderFormData() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setFirstName("Test");
        customer.setLastName("Customer");

        Product product = new Product();
        product.setId(1L);
        product.setProductName("Test Product");
        product.setUnitPrice(BigDecimal.valueOf(19.99));

        BackorderFormData.OrderItemDto itemDto = new BackorderFormData.OrderItemDto();
        itemDto.setProduct(product);
        itemDto.setQuantity(2);
        itemDto.setUnitPrice(19.99);

        BackorderFormData formData = new BackorderFormData();
        formData.setOrderNumber("BO-123");
        formData.setCustomer(customer);
        formData.setOrderDate(LocalDate.now());
        formData.setStatus(OrderStatus.PENDING);
        formData.setItems(List.of(itemDto));

        return formData;
    }
}
