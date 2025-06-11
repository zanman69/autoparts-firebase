package com.example.vaadindashboard.views;

import com.example.vaadindashboard.components.BackorderForm;
import com.example.vaadindashboard.dto.BackorderFormData;
import com.example.vaadindashboard.model.Backorder;
import com.example.vaadindashboard.model.BackorderItem;
import com.example.vaadindashboard.model.OrderStatus;
import com.example.vaadindashboard.service.BackorderService;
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

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@PageTitle("Backorders | Dashboard")
@Route(value = "backorders", layout = MainLayout.class)
public class BackordersView extends VerticalLayout {

    private final BackorderService backorderService;
    private final CustomerService customerService;
    private final ProductService productService;

    private final Grid<Backorder> grid = new Grid<>(Backorder.class, false);
    private final TextField searchField = new TextField();
    private final ComboBox<String> statusFilter = new ComboBox<>("Status");
    private final Button newBackorderBtn = new Button("New Backorder", new Icon(VaadinIcon.PLUS));

    private Dialog formDialog;
    private BackorderForm backorderForm;

    @Autowired
    public BackordersView(BackorderService backorderService,
                         CustomerService customerService,
                         ProductService productService) {
        this.backorderService = backorderService;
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
    private void init() {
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
        List<Backorder> backorders = backorderService.findAll();
        String searchTerm = searchField.getValue();
        String status = statusFilter.getValue();
        
        List<Backorder> filteredBackorders = backorders.stream()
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
    
    private void configureForm() {
        backorderForm = new BackorderForm(customerService, productService);
        formDialog = new Dialog(backorderForm);
        formDialog.setWidth("1000px");
        formDialog.setMaxWidth("90vw");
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
        // Convert items if needed - implement based on your BackorderFormData structure
        return formData;
    }
    
    private void saveBackorder(BackorderForm.SaveEvent event) {
        if (event == null) return;
        
        BackorderFormData formData = event.getBackorderFormData();
        if (formData == null) return;
        
        try {
            Backorder backorder = convertToEntity(formData);
            backorderService.save(backorder);
            
            Notification.show("Backorder saved successfully");
            formDialog.close();
            updateList();
        } catch (Exception e) {
            Notification.show("Error saving backorder: " + e.getMessage(), 5000, 
                Notification.Position.MIDDLE);
        }
    }
    
    private Backorder convertToEntity(BackorderFormData formData) {
        Backorder backorder = formData.getId() != null ? 
            backorderService.findById(formData.getId()).orElse(new Backorder()) : 
            new Backorder();
            
        backorder.setOrderNumber(formData.getOrderNumber());
        backorder.setCustomer(formData.getCustomer());
        backorder.setOrderDate(formData.getOrderDate());
        backorder.setStatus(formData.getStatus());
        
        return backorder;
    }
    
    private void deleteBackorderFromForm(BackorderForm.DeleteEvent event) {
        if (event != null && event.getBackorderFormData() != null && event.getBackorderFormData().getId() != null) {
            Optional<Backorder> backorderOpt = backorderService.findById(event.getBackorderFormData().getId());
            if (backorderOpt.isPresent()) {
                confirmAndDeleteBackorder(backorderOpt.get());
            }
        }
    }
    
    private void confirmAndDeleteBackorder(Backorder backorder) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Delete Backorder");
        dialog.setText("Are you sure you want to delete backorder " + backorder.getOrderNumber() + "?");
        dialog.setCancelable(true);
        dialog.setConfirmText("Delete");
        dialog.setConfirmButtonTheme("error primary");
        
        dialog.addConfirmListener(e -> {
            try {
                backorderService.deleteById(backorder.getId());
                updateList();
                formDialog.close();
                Notification.show("Backorder deleted successfully");
            } catch (Exception ex) {
                Notification.show("Error deleting backorder: " + ex.getMessage(), 5000, 
                    Notification.Position.MIDDLE);
            }
        });
        
        dialog.open();
    }
    
    private Span formatStatus(Backorder backorder) {
        if (backorder == null || backorder.getStatus() == null) {
            return new Span("UNKNOWN");
        }
        
        String status = backorder.getStatus().name();
        Span statusBadge = new Span(status);
        
        switch (status) {
            case "PENDING" -> {
                statusBadge.getElement().getThemeList().add("badge");
                statusBadge.getElement().getThemeList().add("contrast");
            }
            case "PROCESSING" -> 
                statusBadge.getElement().getThemeList().add("badge primary");
            case "FULFILLED" -> 
                statusBadge.getElement().getThemeList().add("badge success");
            case "CANCELLED" -> 
                statusBadge.getElement().getThemeList().add("badge error");
        }
        
        return statusBadge;
    }
}