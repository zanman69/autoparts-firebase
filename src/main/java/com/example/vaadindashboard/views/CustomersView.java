package com.example.vaadindashboard.views;

import com.example.vaadindashboard.model.Customer;
import com.example.vaadindashboard.service.CustomerService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

@PageTitle("Customers | Dashboard")
@Route(value = "customers", layout = MainLayout.class)
public class CustomersView extends VerticalLayout {
    
    private final CustomerService customerService;
    private final Grid<Customer> grid = new Grid<>(Customer.class, false);
    private final TextField searchField = new TextField();
    private final Map<String, Grid.Column<Customer>> columnMap = new HashMap<>();
    private final Set<String> visibleColumns = new HashSet<>();
    
    // Default visible columns
    private static final Set<String> DEFAULT_VISIBLE_COLUMNS = Set.of(
        "id", "firstName", "lastName", "email", "phone"
    );

    @Autowired
    public CustomersView(CustomerService customerService) {
        this.customerService = customerService;
        setSizeFull();
        setPadding(true);
        
        add(
            createHeader(),
            createToolbar(),
            grid
        );
    }
    
    @PostConstruct
    private void init() {
        configureGrid();
        updateList();
    }
    
    private Component createHeader() {
        H2 header = new H2("Customer Management");
        header.getStyle().set("margin", "0 0 1rem 0");
        return header;
    }
    
    private Component createToolbar() {
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setAlignItems(FlexComponent.Alignment.BASELINE);
        
        // Search field
        searchField.setPlaceholder("Search by name, email or phone...");
        searchField.setPrefixComponent(new Icon(VaadinIcon.SEARCH));
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> updateList());
        
        // Column visibility selector
        MultiSelectComboBox<String> columnSelector = new MultiSelectComboBox<>();
        columnSelector.setItems("ID", "First Name", "Last Name", "Email", "Phone");
        columnSelector.setValue(Set.of("ID", "First Name", "Last Name", "Email", "Phone"));
        columnSelector.setPlaceholder("Columns");
        columnSelector.setWidth("200px");
        columnSelector.addValueChangeListener(e -> {
            Set<String> selected = e.getValue();
            visibleColumns.clear();
            
            // Map display names to column keys
            if (selected.contains("ID")) visibleColumns.add("id");
            if (selected.contains("First Name")) visibleColumns.add("firstName");
            if (selected.contains("Last Name")) visibleColumns.add("lastName");
            if (selected.contains("Email")) visibleColumns.add("email");
            if (selected.contains("Phone")) visibleColumns.add("phone");
            
            updateColumnVisibility();
        });
        
        // Add all columns to be visible by default
        visibleColumns.addAll(DEFAULT_VISIBLE_COLUMNS);
        
        // Add components to toolbar
        toolbar.add(searchField, columnSelector);
        toolbar.setFlexGrow(1, searchField);
        
        return toolbar;
    }
    
    private void configureGrid() {
        grid.setSizeFull();
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.setPageSize(20);
        
        // Configure columns
        columnMap.put("id", grid.addColumn(Customer::getId)
            .setHeader("ID")
            .setSortable(true)
            .setKey("id"));
            
        columnMap.put("firstName", grid.addColumn(Customer::getFirstName)
            .setHeader("First Name")
            .setSortable(true)
            .setKey("firstName"));
            
        columnMap.put("lastName", grid.addColumn(Customer::getLastName)
            .setHeader("Last Name")
            .setSortable(true)
            .setKey("lastName"));
            
        columnMap.put("email", grid.addColumn(Customer::getEmail)
            .setHeader("Email")
            .setSortable(true)
            .setKey("email"));
            
        columnMap.put("phone", grid.addColumn(Customer::getPhone)
            .setHeader("Phone")
            .setSortable(true)
            .setKey("phone"));
            
        // Set initial column visibility
        updateColumnVisibility();
    }
    
    private void updateColumnVisibility() {
        columnMap.forEach((key, column) -> 
            column.setVisible(visibleColumns.contains(key))
        );
    }
    
    private void updateList() {
        String searchTerm = searchField.getValue();
        List<Customer> customers;
        
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            customers = customerService.findAll();
        } else {
            customers = customerService.search(searchTerm);
        }
        
        grid.setItems(customers);
    }
}
