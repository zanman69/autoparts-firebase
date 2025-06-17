package com.example.vaadindashboard.components;

import com.example.vaadindashboard.dto.BackorderFormData;
import com.example.vaadindashboard.model.Customer;
import com.example.vaadindashboard.model.OrderStatus;
import com.example.vaadindashboard.model.Product;
import com.example.vaadindashboard.service.CustomerService;
import com.example.vaadindashboard.service.ProductService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.html.Div;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.shared.Registration;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;


public class BackorderForm extends FormLayout {
    
    @SuppressWarnings("unused")
    private final CustomerService customerService;
    @SuppressWarnings("unused")
    private final ProductService productService;
    private final Binder<BackorderFormData> binder = new BeanValidationBinder<>(BackorderFormData.class);
    private BackorderFormData backorderFormData;
    
    // Form fields
    private final TextField orderNumber = new TextField("Order #");
    private final ComboBox<Customer> customer = new ComboBox<>("Customer");
    private final DatePicker orderDate = new DatePicker("Order Date");
    private final DatePicker expectedCompletionDate = new DatePicker("Expected Completion");
    private final ComboBox<OrderStatus> status = new ComboBox<>("Status");
    private final TextArea notes = new TextArea("Notes");
    private final Grid<BackorderFormData.OrderItemDto> itemsGrid = new Grid<>();

    // Product search fields
    private final ComboBox<String> searchType = new ComboBox<>("Search By");
    private final TextField productSearch = new TextField("Search Product");
    private final ComboBox<Product> productSelect = new ComboBox<>("Select Product");
    private final IntegerField quantity = new IntegerField("Quantity");
    private final NumberField unitPrice = new NumberField("Unit Price");
    private final Div searchLoadingIndicator = new Div();

    // Product list for search results
    private List<Product> searchResults = new ArrayList<>();
    private static final int SEARCH_PAGE_SIZE = 20;

    // Buttons
    private final Button save = new Button("Save");
    private final Button delete = new Button("Delete");
    private final Button close = new Button("Cancel");
    private final Button addItem = new Button("Add Item");

    @Autowired
    public BackorderForm(CustomerService customerService, ProductService productService) {
        this.customerService = customerService;
        this.productService = productService;
        // Initialize the backorder form data
        this.backorderFormData = new BackorderFormData();

        addClassName("backorder-form");
        setResponsiveSteps(
            new FormLayout.ResponsiveStep("0", 1),
            new FormLayout.ResponsiveStep("600px", 2, FormLayout.ResponsiveStep.LabelsPosition.ASIDE)
        );

        configureForm();
        configureGrid();
        configureButtons();

        // Initialize form data with default values
        initFormData();

        // Create left side panel
        VerticalLayout leftPanel = new VerticalLayout();
        leftPanel.setPadding(false);
        leftPanel.setSpacing(false);
        leftPanel.setWidth("300px");
        leftPanel.getStyle().set("margin-right", "1rem");

        // Create right side panel (items grid)
        VerticalLayout rightPanel = new VerticalLayout();
        rightPanel.setPadding(false);
        rightPanel.setSpacing(false);
        rightPanel.setFlexGrow(1, itemsGrid);
        rightPanel.setWidthFull();

        // Add components to left panel
        leftPanel.add(
            new H3("Backorder Details"),
            orderNumber,
            customer,
            orderDate,
            expectedCompletionDate,
            status,
            notes
        );

        // Create main layout
        HorizontalLayout mainLayout = new HorizontalLayout(leftPanel, createItemsSection());
        mainLayout.setWidthFull();
        mainLayout.setFlexGrow(1, rightPanel);

        add(
            mainLayout,
            createButtonsLayout()
        );

        // Bind form fields to BackorderFormData
        binder.bindInstanceFields(this);
    }

    private void initFormData() {
        // Set default values for the form
        backorderFormData.setOrderDate(LocalDate.now());
        backorderFormData.setStatus(OrderStatus.PENDING);

        // Set the form data to the binder
        binder.readBean(backorderFormData);
    }

    private void configureForm() {
        // Initialize form data with empty customer
        backorderFormData.setCustomer(null);

        // Configure customer combo with search functionality
        configureCustomerSearch();

        // Set default currency to Rand
        unitPrice.setPrefixComponent(new Span("R"));

        // Configure status combo
        status.setItems(OrderStatus.values());
        status.setItemLabelGenerator(OrderStatus::name);
        status.setWidthFull();

        // Configure dates
        orderDate.setWidthFull();
        expectedCompletionDate.setWidthFull();
        expectedCompletionDate.setMin(LocalDate.now());

        // Configure notes
        notes.setWidthFull();
        notes.setMaxHeight("150px");
        notes.setPlaceholder("Enter any additional notes here...");

        // Set field widths
        orderNumber.setWidthFull();

        // Configure product search
        configureProductSearch();

        // Set required fields
        orderNumber.setReadOnly(true);
        orderDate.setReadOnly(true);
    }

    private void configureCustomerSearch() {
        // Configure the ComboBox
        customer.setItemLabelGenerator(customer -> 
            String.format("%s %s (%s)", 
                customer.getFirstName(), 
                customer.getLastName(),
                customer.getEmail() != null ? customer.getEmail() : "No email"
            )
        );
        
        customer.setAllowCustomValue(false);
        customer.setClearButtonVisible(true);
        customer.setPlaceholder("Search by name, email, or phone...");
        customer.setRequired(true);
        customer.setRequiredIndicatorVisible(true);

        // Set up the data provider with both fetch and count callbacks
        customer.setItems(query -> {
            String filter = query.getFilter().orElse("");
            if (filter.length() < 2) {
                return Stream.empty();
            }
            try {
                // Apply pagination to the query
                List<Customer> customers = customerService.search(
                    filter, 
                    query.getOffset(), 
                    query.getLimit()
                );
                System.out.println("Found " + customers.size() + " customers matching: " + filter);
                return customers.stream();
            } catch (Exception e) {
                e.printStackTrace();
                return Stream.empty();
            }
        }, query -> {
            String filter = query.getFilter().orElse("");
            if (filter.length() < 2) {
                return 0;
            }
            try {
                return customerService.countSearchResults(filter);
            } catch (Exception e) {
                e.printStackTrace();
                return 0;
            }
        });

        // Handle selection
        customer.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                backorderFormData.setCustomer(e.getValue());
            } else {
                backorderFormData.setCustomer(null);
            }
        });
        
        // Set the customer in the form data if it exists
        if (backorderFormData.getCustomer() != null && backorderFormData.getCustomer().getId() != null) {
            customerService.findById(backorderFormData.getCustomer().getId()).ifPresent(customer::setValue);
        }
    }

    private void configureProductSearch() {
        // Configure search type dropdown
        searchType.setItems("Internal PN", "Dover PN", "MPD PN", "Masterparts PN", "Product Name");
        searchType.setValue("Internal PN");
        searchType.setWidth("180px");

        // Configure search field
        productSearch.setPlaceholder("Search products...");
        productSearch.setClearButtonVisible(true);
        productSearch.setWidthFull();

        // Add debounce to search to avoid too many requests
        productSearch.addValueChangeListener(e -> {
            String searchTerm = e.getValue();
            if (searchTerm != null && searchTerm.length() >= 2) {
                searchProducts(searchTerm);
            } else {
                searchResults.clear();
                productSelect.setItems(searchResults);
                productSelect.clear();
            }
        });

        // Configure loading indicator
        searchLoadingIndicator.setVisible(false);
        searchLoadingIndicator.getStyle()
            .set("margin-left", "0.5em")
            .set("color", "var(--lumo-secondary-text-color)");
        searchLoadingIndicator.add(new Span("Searching..."));

        // Configure product select dropdown
        productSelect.setItemLabelGenerator(p -> {
            String searchTypeValue = searchType.getValue();
            String partNumber = p.getDisplayPartNumber(searchTypeValue);
            return String.format("%s - %s (Stock: %d)", 
                partNumber, 
                p.getProductName(),
                p.getQtyInStock() != null ? p.getQtyInStock() : 0);
        });

        productSelect.setItems(searchResults);
        productSelect.setWidthFull();

        // When a product is selected, update the unit price
        productSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                unitPrice.setValue(e.getValue().getUnitPrice() != null ? 
                    e.getValue().getUnitPrice().doubleValue() : 0.0);
                quantity.setValue(1);
                quantity.focus();
            }
        });

        // Update search when search type changes
        searchType.addValueChangeListener(e -> {
            String searchTerm = productSearch.getValue();
            if (searchTerm != null && searchTerm.length() >= 2) {
                searchProducts(searchTerm);
            } else {
                searchResults.clear();
                productSelect.setItems(searchResults);
                productSelect.clear();
            }
        });
    }

    private void configureGrid() {
        // Configure grid to auto-resize columns based on content
        itemsGrid.setAllRowsVisible(true);

        // Product column with name and part number
        itemsGrid.addComponentColumn(item -> {
            VerticalLayout layout = new VerticalLayout();
            layout.setPadding(false);
            layout.setSpacing(false);

            // Product name
            Span name = new Span(item.getProduct().getProductName());
            name.getStyle().set("font-weight", "500");

            // Part number - use the display part number based on the search type
            String searchTypeValue = searchType.getValue();
            String partNumber = item.getProduct().getDisplayPartNumber(searchTypeValue);
            Span partNumberSpan = new Span("PN: " + partNumber);
            partNumberSpan.getStyle()
                .set("font-size", "var(--lumo-font-size-xs)")
                .set("color", "var(--lumo-secondary-text-color)");

            layout.add(name, partNumberSpan);
            return layout;
        })
        .setHeader("Product")
        .setFlexGrow(2);

        // Quantity column
        itemsGrid.addColumn(BackorderFormData.OrderItemDto::getQuantity)
                .setHeader("Qty")
                .setFlexGrow(0)
                .setWidth("80px");

        // Unit price column
        itemsGrid.addColumn(item -> String.format("R %,.2f", item.getUnitPrice()))
                .setHeader("Unit Price")
                .setFlexGrow(0)
                .setWidth("120px");

        // Total column
        itemsGrid.addColumn(item -> String.format("R %,.2f", item.getQuantity() * item.getUnitPrice()))
                .setHeader("Total")
                .setFlexGrow(0)
                .setWidth("120px");

        // Delete button column
        itemsGrid.addComponentColumn(item -> {
            Button deleteBtn = new Button(VaadinIcon.TRASH.create());
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            deleteBtn.addClickListener(e -> {
                backorderFormData.getItems().remove(item);
                updateItemsGrid();
            });
            return deleteBtn;
        })
        .setFlexGrow(0)
        .setWidth("80px");
    }

    private void configureButtons() {
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        addItem.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        save.addClickShortcut(Key.ENTER);
        close.addClickShortcut(Key.ESCAPE);

        save.addClickListener(event -> validateAndSave());
        delete.addClickListener(event -> fireEvent(new DeleteEvent(this, backorderFormData)));
        close.addClickListener(event -> fireEvent(new CloseEvent(this)));
        addItem.addClickListener(event -> addItemToOrder());
    }

    private Component createItemsSection() {
        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(false);

        // Order Items header with some bottom margin
        H3 itemsHeader = new H3("Order Items");
        itemsHeader.getStyle().set("margin", "0 0 0.5em 0");

        // Search section
        VerticalLayout searchSection = new VerticalLayout();
        searchSection.setSpacing(false);
        searchSection.setPadding(false);
        searchSection.getStyle().set("margin-bottom", "1em");

        // Search help text - more compact and subtle
        com.vaadin.flow.component.html.Span helpText = new com.vaadin.flow.component.html.Span(
            "Search by: Internal PN (exact), Dover/MPD/Masterparts PN (contains), or Product Name (contains)"
        );
        helpText.getElement().getStyle()
            .set("display", "block")
            .set("font-size", "var(--lumo-font-size-xs)")
            .set("color", "var(--lumo-secondary-text-color)")
            .set("margin-bottom", "0.25em");

        // Search controls - more compact
        searchType.setWidth("180px");
        productSearch.setWidthFull();

        HorizontalLayout searchLayout = new HorizontalLayout(searchType, productSearch);
        searchLayout.setDefaultVerticalComponentAlignment(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.BASELINE);
        searchLayout.setWidthFull();
        searchLayout.setSpacing(true);

        searchSection.add(helpText, searchLayout);
        searchSection.setWidthFull();

        // Add item form - more compact and better aligned
        productSelect.setWidth("40%");
        quantity.setWidth("15%");
        unitPrice.setWidth("25%");
        addItem.setWidth("20%");

        HorizontalLayout addItemLayout = new HorizontalLayout(productSelect, quantity, unitPrice, addItem);
        addItemLayout.setDefaultVerticalComponentAlignment(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.BASELINE);
        addItemLayout.setWidthFull();
        addItemLayout.setSpacing(true);

        // Grid settings with proper spacing
        itemsGrid.getStyle()
            .set("margin", "0.5em 0")
            .set("min-height", "200px");

        // Add all components with proper spacing
        layout.add(
            itemsHeader,
            searchSection,
            itemsGrid,
            addItemLayout
        );

        return layout;
    }

    private void addItemToOrder() {
        Product product = productSelect.getValue();
        Integer qty = quantity.getValue();

        if (product != null && qty != null && qty > 0) {
            BackorderFormData.OrderItemDto item = new BackorderFormData.OrderItemDto();
            item.setProduct(product);
            item.setQuantity(qty);
            item.setUnitPrice(unitPrice.getValue() != null ? unitPrice.getValue().doubleValue() : 0.0);

            backorderFormData.getItems().add(item);
            updateItemsGrid();

            // Reset form
            productSearch.clear();
            productSelect.clear();
            quantity.clear();
            unitPrice.clear();
        }
    }

    private void updateItemsGrid() {
        itemsGrid.setItems(backorderFormData.getItems());
    }

    // SEARCH PRODUCTS WITH MULTIPLE SEARCH TYPES
    private void searchProducts(String searchTerm) {
        // Guard clause – empty term
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            searchResults.clear();
            productSelect.setItems(searchResults);
            return;
        }

        // Show loading indicator
        searchLoadingIndicator.setVisible(true);
        productSearch.setSuffixComponent(searchLoadingIndicator);

        // Get the search type
        String searchTypeValue = searchType.getValue();

        // Create a page request for the search
        Pageable pageable = PageRequest.of(0, SEARCH_PAGE_SIZE);

        // Capture UI reference to use inside background thread
        UI ui = UI.getCurrent();

        // Run search in background thread
        new Thread(() -> {
            try {
                Page<Product> results;
                switch (searchTypeValue) {
                    case "Internal PN" -> results = productService.searchByPartNumber(searchTerm, pageable);
                    case "Dover PN" -> results = productService.searchByDoverPn(searchTerm, pageable);
                    case "MPD PN" -> results = productService.searchByMpdPn(searchTerm, pageable);
                    case "Masterparts PN" -> results = productService.searchByMasterpartsPn(searchTerm, pageable);
                    case "Product Name" -> results = productService.searchByProductName(searchTerm, pageable);
                    default -> results = productService.search("", searchTerm, pageable);
                }

                ui.access(() -> {
                    searchResults = new ArrayList<>(results.getContent());
                    productSelect.setItems(searchResults);

                    searchLoadingIndicator.setVisible(false);
                    productSearch.setSuffixComponent(null);
                    productSearch.setHelperText(searchResults.isEmpty() ? "No products found" : null);
                });
            } catch (Exception ex) {
                ui.access(() -> {
                    Notification.show("Error searching products: " + ex.getMessage(), 5000, Notification.Position.MIDDLE);
                    searchLoadingIndicator.setVisible(false);
                    productSearch.setSuffixComponent(null);
                    productSearch.setHelperText("Error searching products");
                });
            }
        }).start();

        // Clear previous selection so user chooses from new results
        productSelect.clear();
    }

    private Component createButtonsLayout() {
        // Configure button variants and click handlers
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        
        // Add keyboard shortcuts
        save.addClickShortcut(Key.ENTER);
        close.addClickShortcut(Key.ESCAPE);
        
        // Configure button click handlers
        save.addClickListener(event -> validateAndSave());
        delete.addClickListener(event -> fireEvent(new DeleteEvent(this, backorderFormData)));
        close.addClickListener(event -> fireEvent(new CloseEvent(this)));
        
        // Create button layout
        HorizontalLayout buttonLayout = new HorizontalLayout(save, delete, close);
        buttonLayout.setSpacing(true);
        buttonLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        buttonLayout.setWidthFull();
        
        // Create a container div to prevent the layout from expanding
        Div buttonContainer = new Div(buttonLayout);
        buttonContainer.setWidth("auto");
        buttonContainer.getStyle()
            .set("margin-left", "auto")
            .set("margin-right", "0");
            
        return buttonContainer;
    }
    
    private void validateAndSave() {
        try {
            // Ensure the customer is set
            if (backorderFormData.getCustomer() == null) {
                Notification.show("Please select a customer");
                return;
            }
            
            // Ensure there are items in the order
            if (backorderFormData.getItems() == null || backorderFormData.getItems().isEmpty()) {
                Notification.show("Please add at least one item to the order");
                return;
            }
            
            // Set the order date if not set
            if (backorderFormData.getOrderDate() == null) {
                backorderFormData.setOrderDate(java.time.LocalDate.now());
            }
            
            // Generate an order number if not set
            if (backorderFormData.getOrderNumber() == null || backorderFormData.getOrderNumber().isEmpty()) {
                backorderFormData.setOrderNumber("BO-" + System.currentTimeMillis());
            }
            
            // Ensure status is set
            if (backorderFormData.getStatus() == null) {
                backorderFormData.setStatus(OrderStatus.PENDING);
            }
            
            // Write the form data back to the bean
            try {
                binder.writeBean(backorderFormData);
                
                // Fire the save event - the BackordersView will handle the actual saving
                fireEvent(new SaveEvent(this, backorderFormData));
                
            } catch (ValidationException e) {
                Notification.show("Validation error: " + e.getMessage());
                e.printStackTrace();
            }
            
        } catch (Exception e) {
            // Handle other errors
            Notification.show("Error saving backorder: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void setBackorder(BackorderFormData backorderFormData) {
        this.backorderFormData = backorderFormData;
        binder.readBean(backorderFormData);
        updateItemsGrid();
    }
    
    // Event classes
    public static abstract class BackorderFormEvent extends ComponentEvent<BackorderForm> {
        private final BackorderFormData backorderFormData;
        
        protected BackorderFormEvent(BackorderForm source, BackorderFormData backorderFormData) {
            super(source, false);
            this.backorderFormData = backorderFormData;
        }
        
        public BackorderFormData getBackorderFormData() {
            return backorderFormData;
        }
    }
    
    public static class SaveEvent extends BackorderFormEvent {
        SaveEvent(BackorderForm source, BackorderFormData backorderFormData) {
            super(source, backorderFormData);
        }
    }
    
    public static class DeleteEvent extends BackorderFormEvent {
        DeleteEvent(BackorderForm source, BackorderFormData backorderFormData) {
            super(source, backorderFormData);
        }
    }
    
    public static class CloseEvent extends BackorderFormEvent {
        CloseEvent(BackorderForm source) {
            super(source, null);
        }
    }
    
    @Override
    public <T extends ComponentEvent<?>> Registration addListener(Class<T> eventType,
            ComponentEventListener<T> listener) {
        return getEventBus().addListener(eventType, listener);
    }
}