package com.example.vaadindashboard.views.suppliers;

import com.example.vaadindashboard.model.Supplier;
import com.example.vaadindashboard.model.SupplierPart;
import com.example.vaadindashboard.service.SupplierPartService;
import com.example.vaadindashboard.service.SupplierService;
import com.example.vaadindashboard.views.MainLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import org.springframework.data.domain.PageRequest;

@Route(value = "supplier-parts", layout = MainLayout.class)
@PageTitle("Supplier Parts | Auto Parts Management")
@AnonymousAllowed
public class SupplierPartsView extends VerticalLayout implements HasUrlParameter<Long> {
    
    private final SupplierService supplierService;
    private final SupplierPartService supplierPartService;
    private final Grid<SupplierPart> grid = new Grid<>();
    private Supplier supplier;
    
    public SupplierPartsView(SupplierService supplierService, SupplierPartService supplierPartService) {
        this.supplierService = supplierService;
        this.supplierPartService = supplierPartService;
        
        addClassName("supplier-parts-view");
        setSizeFull();
        
        configureGrid();
        add(new H2("Supplier Parts"), grid);
    }
    
    private void configureGrid() {
        grid.addClassName("supplier-parts-grid");
        grid.setSizeFull();
        
        grid.addColumn(sp -> sp.getPart() != null ? sp.getPart().getPartNumber() : "").setHeader("Part Number");
        grid.addColumn(sp -> sp.getPart() != null ? sp.getPart().getName() : "").setHeader("Part Name");
        grid.addColumn(SupplierPart::getSupplierPartNumber).setHeader("Supplier Part #");
        grid.addColumn(sp -> sp.getPrice() != null ? "$" + sp.getPrice().toString() : "N/A").setHeader("Price");
        grid.addColumn(sp -> sp.getLeadTimeDays() != null ? sp.getLeadTimeDays() + " days" : "N/A").setHeader("Lead Time");
        grid.addColumn(sp -> sp.isPrimarySupplier() ? "Yes" : "No").setHeader("Primary");
        
        grid.getColumns().forEach(col -> col.setAutoWidth(true));
    }
    
    private void updateList() {
        if (supplier != null) {
            grid.setItems(supplierPartService.findBySupplier(
                supplier, PageRequest.of(0, 100)).getContent());
        } else {
            // Show all supplier parts if no specific supplier is selected
            grid.setItems(supplierPartService.findAll(PageRequest.of(0, 100)).getContent());
        }
    }
    
    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter Long supplierId) {
        if (supplierId != null) {
            supplier = supplierService.findById(supplierId)
                .orElseThrow(() -> new RuntimeException("Supplier not found: " + supplierId));
        }
        updateList();
    }
}
