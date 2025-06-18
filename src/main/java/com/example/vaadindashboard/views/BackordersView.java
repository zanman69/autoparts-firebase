package com.example.vaadindashboard.views;

import com.example.vaadindashboard.components.BackorderForm;
import com.example.vaadindashboard.util.BackorderValidator;
import com.example.vaadindashboard.dto.BackorderFormData;
import com.example.vaadindashboard.model.Backorder;
import com.example.vaadindashboard.model.BackorderItem;
import com.example.vaadindashboard.model.OrderStatus;
import com.example.vaadindashboard.service.CustomerService;
import com.example.vaadindashboard.service.ProductService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

import java.util.stream.Collectors;
import org.springframework.beans.BeanUtils;

/**
 * A sample Vaadin view class.
 * <p>
 * To implement a Vaadin view just extend any Vaadin component. This example
 * uses the VerticalLayout as the base class. You can replace it with any other
 * Vaadin component.
 */

@PageTitle("Backorders | Dashboard")
@Route(value = "backorders", layout = MainLayout.class)
public class BackordersView extends VerticalLayout {
    private static final Logger logger = LoggerFactory.getLogger(BackordersView.class);

    // In-memory storage for backorders
    private static final List<Backorder> inMemoryBackorders = new ArrayList<>();
    
    // Package-private getter for testing
    List<Backorder> getInMemoryBackorders() {
        return inMemoryBackorders;
    }
    
    private final CustomerService customerService;
    private final ProductService productService;

    private final Grid<Backorder> grid = new Grid<>(Backorder.class, false);
    private final TextField searchField = new TextField();
    private final ComboBox<String> statusFilter = new ComboBox<>("Status");
    private final Button newBackorderBtn = new Button("New Backorder", new Icon(VaadinIcon.PLUS));

    private Dialog formDialog;
    private BackorderForm backorderForm;

    @Autowired
    public BackordersView(CustomerService customerService, ProductService productService) {
        this.customerService = customerService;
        this.productService = productService;

        setSizeFull();
        setPadding(true);
        
        add(
            createHeader(),
            createToolbar(),
            grid
        );
    }
    
    @PostConstruct
    /* package-private */ void init() {
        configureGrid();
        configureForm();
        updateList();
    }
    
    private Component createHeader() {
        H2 header = new H2("Backorder Management");
        header.getStyle().set("margin", "0 0 1rem 0");
        return header;
    }
    
    private HorizontalLayout createToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setAlignItems(FlexComponent.Alignment.BASELINE);
        
        // Search field
        searchField.setPlaceholder("Search by order # or customer...");
        searchField.setPrefixComponent(new Icon(VaadinIcon.SEARCH));
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> updateList());
        
        // Status filter
        statusFilter.setItems("All", "PENDING", "PROCESSING", "FULFILLED", "CANCELLED");
        statusFilter.setValue("All");
        statusFilter.addValueChangeListener(e -> updateList());
        
        // New backorder button
        newBackorderBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        newBackorderBtn.addClickListener(e -> addBackorder());
        
        toolbar.add(searchField, statusFilter, newBackorderBtn);
        toolbar.setFlexGrow(1, searchField);
        
        return toolbar;
    }
    
    private void configureGrid() {
        grid.addColumn(Backorder::getOrderNumber)
            .setHeader("Order #")
            .setSortable(true);
            
        grid.addColumn(backorder -> backorder.getCustomer() != null ? 
                backorder.getCustomer().getFullName() : "")
            .setHeader("Customer")
            .setSortable(true);
            
        grid.addColumn(backorder -> backorder.getOrderDate() != null ? 
                backorder.getOrderDate().format(DateTimeFormatter.ISO_LOCAL_DATE) : "")
            .setHeader("Order Date")
            .setSortable(true);
            
        grid.addColumn(this::formatStatus)
            .setHeader("Status")
            .setSortable(true);
            
        grid.addColumn(backorder -> backorder.getItems() != null ? 
                backorder.getItems().stream().mapToInt(BackorderItem::getQuantity).sum() : 0)
            .setHeader("Items")
            .setSortable(true);
        
        grid.addComponentColumn(this::createActionButtons)
            .setHeader("Actions")
            .setFlexGrow(0);
        
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.setHeight("100%");
    }
    
    private HorizontalLayout createActionButtons(Backorder backorder) {
        Button edit = new Button("", new Icon(VaadinIcon.EDIT));
        edit.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        edit.addClickListener(e -> editBackorder(backorder));
        
        Button delete = new Button("", new Icon(VaadinIcon.TRASH));
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
        delete.addClickListener(e -> confirmAndDeleteBackorder(backorder));
        
        return new HorizontalLayout(edit, delete);
    }
    
    private void updateList() {
        String searchTerm = searchField.getValue();
        String status = statusFilter.getValue();
        
        List<Backorder> filteredBackorders = inMemoryBackorders.stream()
            .filter(backorder -> 
                (searchTerm == null || searchTerm.isEmpty() || 
                 (backorder.getOrderNumber() != null && 
                  backorder.getOrderNumber().toLowerCase().contains(searchTerm.toLowerCase())) ||
                 (backorder.getCustomer() != null && 
                  backorder.getCustomer().getFullName() != null &&
                  backorder.getCustomer().getFullName().toLowerCase().contains(searchTerm.toLowerCase()))) &&
                (status == null || status.equals("All") || 
                 (backorder.getStatus() != null && backorder.getStatus().name().equals(status)))
            )
            .toList();
            
        grid.setItems(filteredBackorders);
    }
    
    /**
     * Finds an existing backorder by ID or creates a new one if not found.
     * @param formData The form data containing the backorder ID to look up
     * @param isNew Whether this is expected to be a new backorder
     * @return The found or created backorder
     */
    /**
     * Finds an existing backorder by ID or order number, or creates a new one if not found.
     * This helps prevent duplicate backorders from being created.
     * @param formData The form data containing the backorder information
     * @param isNew Whether this is expected to be a new backorder
     * @return The found or created backorder
     */
    private Backorder findOrCreateBackorder(BackorderFormData formData, boolean isNew) {
        // If we have an ID, try to find by ID first
        if (formData.getId() != null) {
            Backorder existingById = inMemoryBackorders.stream()
                .filter(b -> b.getId() != null && b.getId().equals(formData.getId()))
                .findFirst()
                .orElse(null);
            
            if (existingById != null) {
                logger.debug("Found existing backorder by ID: {}", existingById.getId());
                return existingById;
            }
        }
        
        // If we have an order number, try to find by order number
        if (formData.getOrderNumber() != null && !formData.getOrderNumber().isEmpty()) {
            Backorder existingByOrderNumber = inMemoryBackorders.stream()
                .filter(b -> formData.getOrderNumber().equals(b.getOrderNumber()))
                .findFirst()
                .orElse(null);
                
            if (existingByOrderNumber != null) {
                logger.debug("Found existing backorder by order number: {}", formData.getOrderNumber());
                return existingByOrderNumber;
            }
        }
        
        // If we get here, create a new backorder
        logger.debug("Creating new backorder with order number: {}", 
            formData.getOrderNumber() != null ? formData.getOrderNumber() : "[no order number]");
        return new Backorder();
    }
    
    private void configureForm() {
        backorderForm = new BackorderForm(customerService, productService);
        formDialog = new Dialog(backorderForm);
        formDialog.setWidth("1200px");
        formDialog.setMaxWidth("95vw");
        formDialog.setModal(true);
        formDialog.setCloseOnEsc(false);
        formDialog.setCloseOnOutsideClick(false);
        
        backorderForm.addListener(BackorderForm.SaveEvent.class, this::saveBackorder);
        backorderForm.addListener(BackorderForm.DeleteEvent.class, this::deleteBackorderFromForm);
        backorderForm.addListener(BackorderForm.CloseEvent.class, e -> formDialog.close());
    }
    
    private void addBackorder() {
        BackorderFormData formData = new BackorderFormData();
        formData.setOrderDate(LocalDate.now());
        formData.setStatus(OrderStatus.PENDING);
        formData.setOrderNumber(generateOrderNumber());
        
        backorderForm.setBackorder(formData);
        formDialog.open();
    }
    
    private String generateOrderNumber() {
        return "BO-" + System.currentTimeMillis();
    }
    
    private void editBackorder(Backorder backorder) {
        if (backorder != null) {
            BackorderFormData formData = convertToFormData(backorder);
            backorderForm.setBackorder(formData);
            formDialog.open();
        }
    }
    
    private BackorderFormData convertToFormData(Backorder backorder) {
        BackorderFormData formData = new BackorderFormData();
        formData.setId(backorder.getId());
        formData.setOrderNumber(backorder.getOrderNumber());
        formData.setCustomer(backorder.getCustomer());
        formData.setOrderDate(backorder.getOrderDate());
        formData.setStatus(backorder.getStatus());
        
        // Convert BackorderItems to OrderItemDtos
        if (backorder.getItems() != null) {
            backorder.getItems().forEach(item -> {
                BackorderFormData.OrderItemDto itemDto = new BackorderFormData.OrderItemDto();
                itemDto.setProduct(item.getProduct());
                itemDto.setQuantity(item.getQuantity());
                itemDto.setUnitPrice(item.getUnitPrice() != null ? item.getUnitPrice().doubleValue() : 0.0);
                formData.getItems().add(itemDto);
            });
        }
        
        logger.debug("Converted backorder {} to form data with {} items", backorder.getId(), 
            formData.getItems() != null ? formData.getItems().size() : 0);
            
        return formData;
    }
    
    /**
     * Saves a backorder with validation and error handling
     * @param event The save event containing the backorder form data
     */
    // Package-private for testing
    void saveBackorder(BackorderForm.SaveEvent event) {
        // Log thread and event details to help track duplicate saves
        logger.info("=== Starting to save backorder. Thread: {} ===", Thread.currentThread().getName());
        
        // Log the stack trace to see where the save is being triggered from
        logger.debug("Save event triggered from:", new Exception("Save event stack trace"));
        
        BackorderFormData formData = event.getBackorderFormData();
        logger.info("Processing backorder form data - ID: {}, Order #: {}", 
            formData.getId() != null ? formData.getId() : "[NEW]", 
            formData.getOrderNumber());
        
        // Log current state of in-memory backorders for debugging
        logger.debug("Current in-memory backorders ({}): {}", 
            inMemoryBackorders.size(),
            inMemoryBackorders.stream()
                .map(b -> String.format("%s (ID: %s, #%s)", 
                    b.getCustomer() != null ? b.getCustomer().toString() : "No Customer", 
                    b.getId(), 
                    b.getOrderNumber()))
                .collect(Collectors.joining(", ", "[", "]")));
        
        try {
            // Validate the form data before processing
            logger.debug("Validating backorder form data");
            BackorderValidator.validateBackorder(formData);
            
            // Find existing backorder or create new one
            final boolean isNew = formData.getId() == null;
            final Backorder backorder = findOrCreateBackorder(formData, isNew);
            final boolean isEffectivelyNew = backorder.getId() == null; // Check if it's actually new after lookup
            
            logger.info("Backorder - isNew: {}, isEffectivelyNew: {}, ID: {}, Order #: {}", 
                isNew, isEffectivelyNew, 
                backorder.getId() != null ? backorder.getId() : "[NEW]",
                backorder.getOrderNumber() != null ? backorder.getOrderNumber() : "[NO NUMBER]");
            
            // Check for potential duplicate backorders
            if (isEffectivelyNew) {
                // For new backorders, check if one with the same order number already exists
                inMemoryBackorders.stream()
                    .filter(b -> b.getOrderNumber() != null && b.getOrderNumber().equals(formData.getOrderNumber()))
                    .findFirst()
                    .ifPresent(duplicate -> {
                        String msg = String.format("WARNING: Found existing backorder with same order number #%s (ID: %s). " +
                            "This could indicate a duplicate save event.", 
                            duplicate.getOrderNumber(), duplicate.getId());
                        logger.warn(msg);
                        Notification.show("Warning: An order with this number already exists. Please verify the order details.", 
                            5000, Notification.Position.MIDDLE);
                    });
            }
            
            // Make a copy of the current state for logging
            Backorder originalBackorder = null;
            if (!isEffectivelyNew) {
                try {
                    originalBackorder = new Backorder();
                    BeanUtils.copyProperties(originalBackorder, backorder);
                } catch (Exception e) {
                    logger.warn("Could not create backup of backorder for logging", e);
                }
            }
            
            // Update backorder fields
            backorder.setOrderNumber(formData.getOrderNumber());
            backorder.setCustomer(formData.getCustomer());
            backorder.setOrderDate(formData.getOrderDate());
            backorder.setStatus(formData.getStatus());
            
            // Clear existing items if any
            int existingItemCount = backorder.getItems() != null ? backorder.getItems().size() : 0;
            logger.debug("Clearing {} existing items from backorder", existingItemCount);
            if (backorder.getItems() != null) {
                backorder.getItems().clear();
            } else {
                backorder.setItems(new ArrayList<>());
            }
            
            // Log before and after state for debugging
            if (originalBackorder != null) {
                logger.debug("Original backorder state: {}", originalBackorder);
                logger.debug("Updated backorder state: {}", backorder);
            }
            
            // Add new items using the helper method to maintain bidirectional relationship
            if (formData.getItems() != null) {
                logger.debug("Adding {} items to backorder", formData.getItems().size());
                formData.getItems().forEach(itemDto -> {
                    BackorderItem item = new BackorderItem();
                    item.setProduct(itemDto.getProduct());
                    item.setQuantity(itemDto.getQuantity());
                    
                    // Convert double to BigDecimal with proper rounding
                    BigDecimal unitPrice = BigDecimal.valueOf(itemDto.getUnitPrice())
                        .setScale(2, RoundingMode.HALF_UP);
                    item.setUnitPrice(unitPrice);
                    
                    // Use helper method to maintain bidirectional relationship
                    backorder.addItem(item);
                    logger.trace("Added item: {} x {} (R {})", 
                        item.getQuantity(),
                        item.getProduct() != null ? item.getProduct().getProductName() : "Unknown",
                        item.getUnitPrice());
                });
            } else {
                logger.debug("No items to add to backorder");
            }
            
            // For new backorders, generate ID and add to the list
            if (isEffectivelyNew) {
                long maxId = inMemoryBackorders.stream()
                    .mapToLong(Backorder::getId)
                    .max()
                    .orElse(0L);
                backorder.setId(maxId + 1);
                inMemoryBackorders.add(backorder);
                logger.info("Created new backorder with ID: {} and {} items. Order #: {}", 
                    backorder.getId(), backorder.getItems().size(), backorder.getOrderNumber());
            } else {
                logger.info("Updated backorder with ID: {} (now has {} items). Order #: {}", 
                    backorder.getId(), backorder.getItems().size(), backorder.getOrderNumber());
            }
            
            // Log the current state of in-memory backorders
            logger.debug("Current backorders in memory ({}):", inMemoryBackorders.size());
            inMemoryBackorders.forEach(b -> 
                logger.debug("  - ID: {}, Order #: {}, Items: {}", 
                    b.getId(), b.getOrderNumber(), b.getItems().size()));
            
            // Update UI
            updateList();
            
            // Show success notification
            String message = String.format("Backorder #%s saved successfully", backorder.getOrderNumber());
            Notification.show(message, 3000, Notification.Position.TOP_END);
            logger.info("Backorder saved successfully: {}", backorder);
            
            // Close the dialog and reset the form
            formDialog.close();
            backorderForm.resetForm();
            
        } catch (IllegalArgumentException e) {
            // Validation error - show user-friendly message
            String errorMsg = "Validation error: " + e.getMessage();
            logger.warn("Validation failed: {}", e.getMessage(), e);
            Notification.show(errorMsg, 5000, Notification.Position.TOP_END);
            
        } catch (Exception e) {
            // Unexpected error - log details and show generic message
            String errorMsg = "An unexpected error occurred while saving the backorder";
            logger.error("Error saving backorder: {}", e.getMessage(), e);
            Notification.show(errorMsg, 5000, Notification.Position.TOP_END);
        }
    }
    
    private Backorder convertToEntity(BackorderFormData formData) {
        Backorder backorder = formData.getId() != null ? 
            inMemoryBackorders.stream().filter(b -> b.getId().equals(formData.getId())).findFirst().orElse(new Backorder()) : 
            new Backorder();
            
        backorder.setOrderNumber(formData.getOrderNumber());
        backorder.setCustomer(formData.getCustomer());
        backorder.setOrderDate(formData.getOrderDate());
        backorder.setStatus(formData.getStatus());
        
        return backorder;
    }
    
    private void deleteBackorderFromForm(BackorderForm.DeleteEvent event) {
        Backorder backorder = convertToEntity(event.getBackorderFormData());
        inMemoryBackorders.removeIf(b -> b.getId().equals(backorder.getId()));
        updateList();
        formDialog.close();
        Notification.show("Backorder removed from memory. Total backorders: " + inMemoryBackorders.size());
    }
    
    private void confirmAndDeleteBackorder(Backorder backorder) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Delete Backorder");
        dialog.setText("Are you sure you want to delete backorder " + backorder.getOrderNumber() + "?");
        dialog.setCancelable(true);
        dialog.setConfirmText("Delete");
        dialog.setConfirmButtonTheme("error primary");
        
        dialog.addConfirmListener(e -> {
            inMemoryBackorders.removeIf(b -> b.getId().equals(backorder.getId()));
            updateList();
            formDialog.close();
            Notification.show("Backorder removed from memory. Total backorders: " + inMemoryBackorders.size());
        });
        
        dialog.open();
    }
    
    private Span formatStatus(Backorder backorder) {
        if (backorder == null || backorder.getStatus() == null) {
            return createStatusBadge("UNKNOWN", "Status is unknown", "contrast");
        }
        
        String status = backorder.getStatus().name();
        String tooltip = "";
        String theme = "";
        
        switch (status) {
            case "PENDING" -> {
                tooltip = "Order is pending processing";
                theme = "contrast";
            }
            case "PROCESSING" -> {
                tooltip = "Order is being processed";
                theme = "primary";
            }
            case "FULFILLED" -> {
                tooltip = "Order has been fulfilled";
                theme = "success";
            }
            case "CANCELLED" -> {
                tooltip = "Order has been cancelled";
                theme = "error";
            }
            default -> {
                tooltip = "Unknown status";
                theme = "contrast";
            }
        }
        
        return createStatusBadge(status, tooltip, theme);
    }
    
    private Span createStatusBadge(String text, String tooltip, String theme) {
        Span badge = new Span(text);
        badge.getElement().getThemeList().add("badge");
        if (theme != null && !theme.isEmpty()) {
            badge.getElement().getThemeList().add("badge " + theme);
        }
        badge.getElement().setAttribute("title", tooltip);
        badge.getStyle()
            .set("font-weight", "500")
            .set("padding", "0.25rem 0.5rem")
            .set("border-radius", "0.25rem");
        return badge;
    }
}