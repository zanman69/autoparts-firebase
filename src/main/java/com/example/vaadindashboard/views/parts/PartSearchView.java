package com.example.vaadindashboard.views.parts;

import com.example.vaadindashboard.model.Part;
import com.example.vaadindashboard.model.PartSupersession;
import com.example.vaadindashboard.model.SupplierPart;
import com.example.vaadindashboard.service.PartService;
import com.example.vaadindashboard.service.PartSupersessionService;
import com.example.vaadindashboard.service.SupplierPartService;
import com.example.vaadindashboard.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;
import org.springframework.data.domain.PageRequest;

@PageTitle("Part Search | Auto Parts Management")
@Route(value = "parts/search", layout = MainLayout.class)
public class PartSearchView extends VerticalLayout {

    private final PartService partService;
    private final PartSupersessionService supersessionService;
    private final SupplierPartService supplierPartService;
    
    private final TextField searchField = new TextField("Part Number");
    private final Button searchButton = new Button("Search");
    private final VerticalLayout resultsLayout = new VerticalLayout();
    
    public PartSearchView(PartService partService, 
                         PartSupersessionService supersessionService,
                         SupplierPartService supplierPartService) {
        this.partService = partService;
        this.supersessionService = supersessionService;
        this.supplierPartService = supplierPartService;
        
        addClassName("part-search-view");
        setSizeFull();
        
        configureSearch();
        add(
            new H2("Part Search"),
            new HorizontalLayout(searchField, searchButton),
            resultsLayout
        );
    }
    
    private void configureSearch() {
        searchField.setPlaceholder("Enter part number...");
        searchButton.addClickListener(e -> searchPart());
        searchField.addKeyPressListener(e -> {
            if (e.getKey().getKeys().contains("Enter")) {
                searchPart();
            }
        });
    }
    
    private void searchPart() {
        String partNumber = searchField.getValue().trim();
        if (partNumber.isEmpty()) {
            Notification.show("Please enter a part number");
            return;
        }
        
        resultsLayout.removeAll();
        
        partService.findByPartNumber(partNumber).ifPresentOrElse(
            part -> {
                // Check if part is superseded
                List<PartSupersession> supersessions = supersessionService.findBySupersededPart(part, PageRequest.of(0, 1)).getContent();
                if (!supersessions.isEmpty()) {
                    showSupersessionWarning(supersessions.get(0));
                }
                
                showPartDetails(part);
                showSupplierInfo(part);
            },
            () -> Notification.show("Part not found")
        );
    }
    
    private void showSupersessionWarning(PartSupersession supersession) {
        Div warning = new Div();
        warning.addClassName("supersession-warning");
        warning.getStyle()
            .set("background-color", "#fff3cd")
            .set("border-left", "4px solid #ffc107")
            .set("padding", "1rem")
            .set("margin", "1rem 0");
            
        Icon icon = VaadinIcon.WARNING.create();
        icon.setColor("orange");
        
        Span message = new Span();
        message.add(icon, new Span(String.format(
            " Part number '%s' has been superseded. Reason: %s",
            supersession.getSupersededPart().getPartNumber(),
            supersession.getReason()
        )));
        
        warning.add(message);
        resultsLayout.add(warning);
        
        // Add current part section
        Div currentPartHeader = new Div();
        currentPartHeader.addClassName("current-part-header");
        currentPartHeader.setText("Current Part:");
        resultsLayout.add(currentPartHeader);
    }
    
    private void showPartDetails(Part part) {
        VerticalLayout details = new VerticalLayout();
        details.addClassName("part-details");
        
        details.add(new Span("Part Number: " + part.getPartNumber()));
        details.add(new Span("Description: " + part.getName()));
        details.add(new Span("Category: " + part.getCategory()));
        details.add(new Span("Price: $" + part.getPrice()));
        details.add(new Span("In Stock: " + part.getQuantityInStock()));
        
        resultsLayout.add(details);
    }
    
    private void showSupplierInfo(Part part) {
        List<SupplierPart> supplierParts = supplierPartService.findByPart(part, PageRequest.of(0, 100)).getContent();
        
        if (!supplierParts.isEmpty()) {
            H2 supplierHeader = new H2("Available from Suppliers:");
            resultsLayout.add(supplierHeader);
            
            Grid<SupplierPart> supplierGrid = new Grid<>();
            supplierGrid.addColumn(sp -> sp.getSupplier().getName()).setHeader("Supplier");
            supplierGrid.addColumn(SupplierPart::getSupplierPartNumber).setHeader("Supplier Part #");
            supplierGrid.addColumn(sp -> "$" + sp.getPrice()).setHeader("Price");
            supplierGrid.addColumn(sp -> sp.getLeadTimeDays() + " days").setHeader("Lead Time");
            
            supplierGrid.setItems(supplierParts);
            resultsLayout.add(supplierGrid);
        }
    }
}
