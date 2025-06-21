package com.example.vaadindashboard.views;

import com.example.vaadindashboard.model.Customer;
import com.example.vaadindashboard.service.CustomerService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.security.PermitAll;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

@PageTitle("Customers | Dashboard")
@Route(value = "customers", layout = MainLayout.class)
@PermitAll
public class CustomersView extends VerticalLayout {
    
    private final CustomerService customerService;
    private final Grid<Customer> grid = new Grid<>(Customer.class, false);
    private final TextField searchField = new TextField();
    private final Button newCustomerBtn = new Button("New Customer", new Icon(VaadinIcon.PLUS));
    private final Button deleteSelectedBtn = new Button("Delete Selected", new Icon(VaadinIcon.TRASH));
    private final Map<String, Grid.Column<Customer>> columnMap = new LinkedHashMap<>();
    private final Set<String> visibleColumns = new HashSet<>();
    private final Set<Customer> selectedCustomers = new HashSet<>();
    
    // Default visible columns
    private static final Set<String> DEFAULT_VISIBLE_COLUMNS = Set.of(
        "id", "firstName", "lastName", "email", "phone", "actions"
    );
    private static final Set<String> ALWAYS_VISIBLE_COLUMNS = Set.of("actions");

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
            
            // Always include actions column
            visibleColumns.add("actions");
            updateColumnVisibility();
        });
        
        // Add all columns to be visible by default
        visibleColumns.addAll(DEFAULT_VISIBLE_COLUMNS);
        
        // Configure buttons
        newCustomerBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        newCustomerBtn.addClickListener(e -> showCustomerForm(new Customer()));
        
        deleteSelectedBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
        deleteSelectedBtn.setEnabled(false);
        deleteSelectedBtn.addClickListener(e -> confirmDeleteSelected());
        
        // Add components to toolbar
        toolbar.add(searchField, columnSelector, newCustomerBtn, deleteSelectedBtn);
        toolbar.setFlexGrow(1, searchField);
        
        return toolbar;
    }
    
    private void configureGrid() {
        grid.setSizeFull();
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.setPageSize(20);
        grid.setSelectionMode(Grid.SelectionMode.MULTI);
        
        // Add checkbox column for selection
        grid.addComponentColumn(customer -> {
            Checkbox checkbox = new Checkbox();
            checkbox.addValueChangeListener(e -> {
                if (e.getValue()) {
                    selectedCustomers.add(customer);
                } else {
                    selectedCustomers.remove(customer);
                }
                updateDeleteButtonState();
            });
            // Set initial checked state
            checkbox.setValue(selectedCustomers.contains(customer));
            return checkbox;
        }).setWidth("60px").setFlexGrow(0);
        
        // Add selection listener to the grid
        grid.asMultiSelect().addSelectionListener(event -> {
            selectedCustomers.clear();
            selectedCustomers.addAll(event.getAllSelectedItems());
            updateDeleteButtonState();
        });
        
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
            
        // Add action column with edit and delete buttons
        columnMap.put("actions", grid.addComponentColumn(customer -> {
            Button editBtn = new Button(new Icon(VaadinIcon.EDIT));
            editBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            editBtn.addClickListener(e -> showCustomerForm(customer));
            
            Button deleteBtn = new Button(new Icon(VaadinIcon.TRASH));
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
            deleteBtn.addClickListener(e -> confirmDelete(customer));
            
            return new HorizontalLayout(editBtn, deleteBtn);
        }).setWidth("120px").setFlexGrow(0));
            
        // Set initial column visibility
        updateColumnVisibility();
    }
    
    private void updateColumnVisibility() {
        columnMap.forEach((key, column) -> 
            column.setVisible(ALWAYS_VISIBLE_COLUMNS.contains(key) || visibleColumns.contains(key))
        );
    }
    
    private void updateList() {
        String searchTerm = searchField.getValue();
        List<Customer> customers;
        
        if (StringUtils.isBlank(searchTerm)) {
            customers = customerService.findAll();
        } else {
            customers = customerService.search(searchTerm);
        }
        
        grid.setItems(customers);
        selectedCustomers.clear();
        updateDeleteButtonState();
    }
    
    private void updateDeleteButtonState() {
        deleteSelectedBtn.setEnabled(!selectedCustomers.isEmpty());
    }
    
    private void showCustomerForm(Customer customer) {
        Dialog dialog = new Dialog();
        dialog.setCloseOnEsc(true);
        dialog.setCloseOnOutsideClick(false);
        
        // Create a copy of the customer to edit
        Customer customerToEdit = new Customer();
        if (customer.getId() != null) {
            // If editing, copy all properties from the existing customer
            customerToEdit.setId(customer.getId());
            customerToEdit.setEmail(customer.getEmail());
            customerToEdit.setFirstName(customer.getFirstName());
            customerToEdit.setLastName(customer.getLastName());
            customerToEdit.setPhone(customer.getPhone());
        }
        
        boolean isNew = customerToEdit.getId() == null;
        dialog.setHeaderTitle((isNew ? "New" : "Edit") + " Customer");
        
        // Create form fields
        TextField firstNameField = new TextField("First Name");
        firstNameField.setRequired(true);
        firstNameField.setWidthFull();
        firstNameField.setAutofocus(true);
        
        TextField lastNameField = new TextField("Last Name");
        lastNameField.setRequired(true);
        lastNameField.setWidthFull();
        
        EmailField emailField = new EmailField("Email");
        emailField.setRequired(true);
        emailField.setWidthFull();
        emailField.setErrorMessage("Please enter a valid email address");
        
        TextField phoneField = new TextField("Phone");
        phoneField.setWidthFull();
        phoneField.setPlaceholder("e.g. +1234567890");
        
        // Create form layout
        VerticalLayout formLayout = new VerticalLayout(
            firstNameField, lastNameField, emailField, phoneField
        );
        formLayout.setPadding(false);
        formLayout.setSpacing(true);
        
        // Bind form to customer
        Binder<Customer> binder = new Binder<>(Customer.class);
        binder.forField(firstNameField)
            .asRequired("First name is required")
            .bind(Customer::getFirstName, Customer::setFirstName);
            
        binder.forField(lastNameField)
            .asRequired("Last name is required")
            .bind(Customer::getLastName, Customer::setLastName);
            
        binder.forField(emailField)
            .asRequired("Valid email is required")
            .withValidator(email -> !customerService.existsByEmail(email) || 
                (customerToEdit.getId() != null && email.equals(customerToEdit.getEmail())), 
                "Email already in use")
            .bind(Customer::getEmail, Customer::setEmail);
            
        binder.forField(phoneField)
            .withValidator(phone -> phone == null || phone.isEmpty() || phone.matches("^\\+?[0-9\\s-]+"), 
                "Please enter a valid phone number")
            .bind(Customer::getPhone, Customer::setPhone);
        
        // Set initial values
        binder.readBean(customerToEdit);
        
        // Save button
        Button saveButton = new Button(isNew ? "Create" : "Save Changes", e -> {
            try {
                if (binder.writeBeanIfValid(customerToEdit)) {
                    customerService.save(customerToEdit);
                    showNotification("Customer " + (isNew ? "created" : "updated") + " successfully");
                    dialog.close();
                    updateList();
                }
            } catch (Exception ex) {
                showNotification("Error saving customer: " + ex.getMessage());
            }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        // Cancel button
        Button cancelButton = new Button("Cancel", e -> dialog.close());
        
        // Add buttons to footer
        HorizontalLayout buttons = new HorizontalLayout(cancelButton, saveButton);
        buttons.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        buttons.setWidthFull();
        buttons.setSpacing(true);
        
        dialog.add(formLayout, buttons);
        dialog.setWidth("500px");
        dialog.open();
    }
    
    private void confirmDelete(Customer customer) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Delete Customer");
        dialog.setText("Are you sure you want to delete " + customer.getFullName() + "?");
        
        dialog.setCancelable(true);
        dialog.setConfirmText("Delete");
        dialog.setConfirmButtonTheme("error primary");
        
        dialog.addConfirmListener(e -> {
            customerService.deleteById(customer.getId());
            showNotification("Customer deleted successfully");
            updateList();
        });
        
        dialog.open();
    }
    
    private void confirmDeleteSelected() {
        if (selectedCustomers.isEmpty()) return;
        
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Delete Selected Customers");
        
        if (selectedCustomers.size() == 1) {
            dialog.setText("Are you sure you want to delete the selected customer?");
        } else {
            dialog.setText("Are you sure you want to delete " + selectedCustomers.size() + " selected customers?");
        }
        
        dialog.setCancelable(true);
        dialog.setConfirmText("Delete");
        dialog.setConfirmButtonTheme("error primary");
        
        dialog.addConfirmListener(e -> {
            selectedCustomers.forEach(customer -> 
                customerService.deleteById(customer.getId())
            );
            showNotification(selectedCustomers.size() + " customer(s) deleted successfully");
            selectedCustomers.clear();
            updateList();
        });
        
        dialog.open();
    }
    
    private void showNotification(String message) {
        Notification notification = new Notification(message, 3000);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        notification.setPosition(Notification.Position.TOP_END);
        notification.open();
    }
}
