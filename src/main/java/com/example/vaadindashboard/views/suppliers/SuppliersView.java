package com.example.vaadindashboard.views.suppliers;

import com.example.vaadindashboard.model.Supplier;
import com.example.vaadindashboard.service.SupplierService;
import com.example.vaadindashboard.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.data.domain.PageRequest;

@PageTitle("Suppliers | Auto Parts Management")
@Route(value = "suppliers", layout = MainLayout.class)
public class SuppliersView extends VerticalLayout {
    private final SupplierService supplierService;
    private final Grid<Supplier> grid = new Grid<>(Supplier.class, false);
    private final TextField filterText = new TextField();

    public SuppliersView(SupplierService supplierService) {
        this.supplierService = supplierService;
        addClassName("suppliers-view");
        setSizeFull();
        configureGrid();
        add(getToolbar(), getContent());
        updateList();
    }

    private void configureGrid() {
        grid.addClassName("suppliers-grid");
        grid.setSizeFull();
        
        grid.addColumn(Supplier::getName).setHeader("Name").setSortable(true);
        grid.addColumn(Supplier::getContactEmail).setHeader("Email");
        grid.addColumn(Supplier::getContactPhone).setHeader("Phone");
        grid.addColumn(Supplier::getWebsite).setHeader("Website");
        
        // Add a column with a button to view parts for this supplier
        grid.addComponentColumn(supplier -> {
            Button viewParts = new Button("View Parts");
            viewParts.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            viewParts.addClickListener(e -> viewSupplierParts(supplier));
            return viewParts;
        }).setHeader("Actions");
        
        grid.getColumns().forEach(col -> col.setAutoWidth(true));
    }
    
    private HorizontalLayout getToolbar() {
        filterText.setPlaceholder("Filter by name...");
        filterText.setClearButtonVisible(true);
        filterText.setValueChangeMode(ValueChangeMode.LAZY);
        filterText.addValueChangeListener(e -> updateList());
        
        Button addSupplierButton = new Button("Add Supplier");
        addSupplierButton.addClickListener(e -> showSupplierForm(new Supplier()));
        
        HorizontalLayout toolbar = new HorizontalLayout(filterText, addSupplierButton);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);
        toolbar.addClassName("toolbar");
        return toolbar;
    }
    
    private VerticalLayout getContent() {
        VerticalLayout content = new VerticalLayout(grid);
        content.addClassName("content");
        content.setSizeFull();
        return content;
    }
    
    private void updateList() {
        String filter = filterText.getValue();
        if (filter == null || filter.isEmpty()) {
            grid.setItems(supplierService.findAll(PageRequest.of(0, 100)).getContent());
        } else {
            grid.setItems(supplierService.search(filter, PageRequest.of(0, 100)).getContent());
        }
    }
    
    private void showSupplierForm(Supplier supplier) {
        SupplierForm form = new SupplierForm(supplier);
        form.setWidth("25em");
        
        Dialog dialog = new Dialog();
        dialog.add(new H2("Supplier Details"), form);
        
        form.addSaveListener(e -> {
            supplierService.save(form.getSupplier());
            updateList();
            dialog.close();
        });
        
        form.addCloseListener(e -> dialog.close());
        
        dialog.open();
    }
    
    private void viewSupplierParts(Supplier supplier) {
        getUI().ifPresent(ui -> ui.navigate("supplier-parts/" + supplier.getId()));
    }
}
