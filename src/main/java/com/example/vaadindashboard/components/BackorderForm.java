package com.example.vaadindashboard.components;

import com.example.vaadindashboard.dto.BackorderFormData;
import com.example.vaadindashboard.model.Customer;
import com.example.vaadindashboard.model.OrderStatus;
import com.example.vaadindashboard.model.Product;
import com.example.vaadindashboard.service.CustomerService;
import com.example.vaadindashboard.service.ProductService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.Key;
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
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.shared.Registration;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BackorderForm extends FormLayout {
    
    private final CustomerService customerService;
    @SuppressWarnings("unused")
    private final ProductService productService;
    private final Binder<BackorderFormData> binder = new BeanValidationBinder<>(BackorderFormData.class);
    private BackorderFormData backorderFormData;
    
    // Form fields
    private final TextField orderNumber = new TextField("Order #");
    private final ComboBox<Customer> customer = new ComboBox<>("Customer");
    private final DatePicker orderDate = new DatePicker("Order Date");
    private final ComboBox<OrderStatus> status = new ComboBox<>("Status");
    private final Grid<BackorderFormData.OrderItemDto> itemsGrid = new Grid<>();
    
    // Product search fields
    private final ComboBox<String> searchType = new ComboBox<>("Search By");
    private final TextField productSearch = new TextField("Search Product");
    private final ComboBox<Product> productSelect = new ComboBox<>("Select Product");
    private final IntegerField quantity = new IntegerField("Quantity");
    private final NumberField unitPrice = new NumberField("Unit Price");
    
    // Mock product data
    private List<Product> mockProducts;
    

    
    // Buttons
    private final Button save = new Button("Save");
    private final Button delete = new Button("Delete");
    private final Button close = new Button("Cancel");
    private final Button addItem = new Button("Add Item");
    
    @Autowired
    public BackorderForm(CustomerService customerService, ProductService productService) {
        this.customerService = customerService;
        this.productService = productService;
        this.productAdditionalInfo = new HashMap<>();
        this.mockProducts = new ArrayList<>();
        
        addClassName("backorder-form");
        
        // Initialize mock products
        this.mockProducts.addAll(createMockProducts());
        
        configureForm();
        configureGrid();
        configureButtons();
        
        // Add components to form
        add(
            new H3("Backorder Details"),
            orderNumber,
            customer,
            orderDate,
            status,
            createItemsSection(),
            createButtonsLayout()
        );
        
        // Bind form fields to BackorderFormData
        binder.bindInstanceFields(this);
    }
    
    private void configureForm() {
        // Configure customer combo
        customer.setItemLabelGenerator(Customer::getFullName);
        customer.setItems(customerService.findAll());
        
        // Configure status combo
        status.setItems(OrderStatus.values());
        status.setItemLabelGenerator(OrderStatus::name);
        
        // Configure product search
        searchType.setItems("Internal PN", "Dover PN", "MPD PN", "Masterparts PN", "Product Name");
        searchType.setValue("Internal PN");
        searchType.setWidth("180px");
        
        productSearch.setPlaceholder("Search products...");
        productSearch.setClearButtonVisible(true);
        productSearch.addValueChangeListener(e -> searchProducts(e.getValue()));
        
        // Configure product select
        productSelect.setItemLabelGenerator(p -> String.format("%s - %s", p.getSku(), p.getName()));
        productSelect.setItems(mockProducts);
        productSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                unitPrice.setValue(e.getValue().getPrice().doubleValue());
                quantity.setValue(1);
            }
        });
        
        // Set required fields
        orderNumber.setReadOnly(true);
        orderDate.setReadOnly(true);
    }
    
    private void configureGrid() {
        itemsGrid.addColumn(item -> item.getProduct().getName()).setHeader("Product");
        itemsGrid.addColumn(BackorderFormData.OrderItemDto::getQuantity).setHeader("Qty");
        itemsGrid.addColumn(BackorderFormData.OrderItemDto::getUnitPrice).setHeader("Unit Price");
        itemsGrid.addColumn(item -> item.getQuantity() * item.getUnitPrice())
                .setHeader("Total");
        
        itemsGrid.addComponentColumn(item -> {
            Button deleteBtn = new Button("Delete");
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            deleteBtn.addClickListener(e -> {
                backorderFormData.getItems().remove(item);
                updateItemsGrid();
            });
            return deleteBtn;
        });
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
        layout.setSpacing(false);
        
        return layout;
    }
    
    private void configureButtons() {
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        addItem.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        
        save.addClickShortcut(Key.ENTER);
        close.addClickShortcut(Key.ESCAPE);
        
        save.addClickListener(event -> validateAndSave());
        delete.addClickListener(event -> fireEvent(new DeleteEvent(this, backorderFormData)));
        close.addClickListener(event -> fireEvent(new CloseEvent(this)));
        addItem.addClickListener(event -> addItemToOrder());
    }
    
    private void addItemToOrder() {
        Product product = productSelect.getValue();
        Integer qty = quantity.getValue();
        
        if (product != null && qty != null && qty > 0) {
            BackorderFormData.OrderItemDto item = new BackorderFormData.OrderItemDto();
            item.setProduct(product);
            item.setQuantity(qty);
            item.setUnitPrice(unitPrice.getValue());
            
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
    
    // Temporary map to store additional product info (in a real app, this would be in the Product entity)
    private final Map<String, Map<String, String>> productAdditionalInfo;
    
    private void searchProducts(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            productSelect.setItems(mockProducts);
            return;
        }
        
        String searchTypeValue = searchType.getValue();
        String searchLower = searchTerm.trim().toLowerCase();
        
        List<Product> filteredProducts = mockProducts.stream()
            .filter(product -> {
                if (searchLower.isEmpty()) return true;
                
                Map<String, String> info = productAdditionalInfo.getOrDefault(product.getSku(), new HashMap<>());
                
                switch (searchTypeValue) {
                    case "Internal PN":
                        return product.getSku() != null && 
                               product.getSku().toLowerCase().contains(searchLower);
                    case "Dover PN":
                        String doverPN = info.get("doverPN");
                        return doverPN != null && doverPN.toLowerCase().contains(searchLower);
                    case "MPD PN":
                        String mpdPN = info.get("mpdPN");
                        return mpdPN != null && mpdPN.toLowerCase().contains(searchLower);
                    case "Masterparts PN":
                        String masterpartsPN = info.get("masterpartsPN");
                        return masterpartsPN != null && masterpartsPN.toLowerCase().contains(searchLower);
                    case "Product Name":
                        return product.getName() != null && 
                               product.getName().toLowerCase().contains(searchLower);
                    default:
                        return false;
                }
            })
            .collect(Collectors.toList());
            
        productSelect.setItems(filteredProducts);
    }
    
    private List<Product> createMockProducts() {
        List<Product> products = new ArrayList<>();
        
        // Brake Disc
        Map<String, String> brakeDiscInfo = new HashMap<>();
        brakeDiscInfo.put("doverPN", "DVR-12345");
        brakeDiscInfo.put("mpdPN", "MPD-BD2023");
        brakeDiscInfo.put("masterpartsPN", "MP-87654");
        products.add(createMockProduct("BRAKE-001", "Front Brake Disc", "BOSCH-BD123", 
            "High-performance brake disc for various models", 89.99, 10, brakeDiscInfo));
        
        // Engine Oil
        Map<String, String> oilInfo = new HashMap<>();
        oilInfo.put("doverPN", "DVR-54321");
        oilInfo.put("mpdPN", "MPD-5W30SYN");
        oilInfo.put("masterpartsPN", "MP-76543");
        products.add(createMockProduct("OIL-501", "Synthetic Engine Oil 5W-30", "MOBIL-1234", 
            "Fully synthetic engine oil for all-weather performance", 34.99, 25, oilInfo));
        
        // Oil Filter
        Map<String, String> filterInfo = new HashMap<>();
        filterInfo.put("doverPN", "DVR-98765");
        filterInfo.put("mpdPN", "MPD-OF100");
        filterInfo.put("masterpartsPN", "MP-98765");
        products.add(createMockProduct("FILT-201", "Oil Filter", "BOSCH-OF123", 
            "Premium oil filter with high dirt-holding capacity", 12.99, 30, filterInfo));
        
        // Spark Plug
        Map<String, String> sparkPlugInfo = new HashMap<>();
        sparkPlugInfo.put("doverPN", "DVR-45678");
        sparkPlugInfo.put("mpdPN", "MPD-SP4");
        sparkPlugInfo.put("masterpartsPN", "MP-45678");
        products.add(createMockProduct("SPK-301", "Iridium Spark Plug", "NGK-1234", 
            "Iridium-tipped spark plug for improved ignition", 8.99, 50, sparkPlugInfo));
        
        // Car Battery
        Map<String, String> batteryInfo = new HashMap<>();
        batteryInfo.put("doverPN", "DVR-13579");
        batteryInfo.put("mpdPN", "MPD-BAT60");
        batteryInfo.put("masterpartsPN", "MP-13579");
        products.add(createMockProduct("BAT-101", "Car Battery 12V 60Ah", "BOSCH-BAT123", 
            "Maintenance-free car battery with high CCA rating", 129.99, 5, batteryInfo));
        
        return products;
    }
    
    private Product createMockProduct(String sku, String name, String mfrPartNo, 
            String description, double price, int stock, Map<String, String> additionalInfo) {
        Product product = new Product();
        product.setSku(sku);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(BigDecimal.valueOf(price));
        product.setStockQuantity(stock);
        
        // Store additional info in our temporary map
        if (additionalInfo != null) {
            productAdditionalInfo.put(sku, new HashMap<>(additionalInfo));
        }
        
        return product;
    }
    
    private void validateAndSave() {
        try {
            binder.writeBean(backorderFormData);
            fireEvent(new SaveEvent(this, backorderFormData));
        } catch (ValidationException e) {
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
    
    private Component createButtonsLayout() {
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickShortcut(Key.ENTER);
        close.addClickShortcut(Key.ESCAPE);

        save.addClickListener(event -> validateAndSave());
        delete.addClickListener(event -> fireEvent(new DeleteEvent(this, backorderFormData)));
        close.addClickListener(event -> fireEvent(new CloseEvent(this)));

        binder.addStatusChangeListener(e -> save.setEnabled(binder.isValid()));
        
        return new HorizontalLayout(save, delete, close);
    }
}
