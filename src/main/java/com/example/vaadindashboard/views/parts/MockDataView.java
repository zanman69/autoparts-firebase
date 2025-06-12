package com.example.vaadindashboard.views.parts;

import com.example.vaadindashboard.service.DummyDataService;
import com.example.vaadindashboard.service.PartService;
import com.example.vaadindashboard.service.PartSupersessionService;
import com.example.vaadindashboard.service.SupplierPartService;
import com.example.vaadindashboard.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

@PageTitle("Mock Data")
@Route(value = "mock-data", layout = MainLayout.class)
public class MockDataView extends VerticalLayout {

    private final DummyDataService dummyDataService;
    private final PartService partService;
    private final SupplierPartService supplierPartService;
    private final PartSupersessionService partSupersessionService;
    
    private final Paragraph statusMessage;

    @Autowired
    public MockDataView(DummyDataService dummyDataService, 
                       PartService partService,
                       SupplierPartService supplierPartService,
                       PartSupersessionService partSupersessionService) {
        this.dummyDataService = dummyDataService;
        this.partService = partService;
        this.supplierPartService = supplierPartService;
        this.partSupersessionService = partSupersessionService;
        
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        
        H2 header = new H2("Load Mock Data");
        Paragraph description = new Paragraph("Use the buttons below to load mock data for testing purposes.");
        statusMessage = new Paragraph();
        statusMessage.getStyle().setColor("var(--lumo-error-text-color)");
        
        Button loadAllButton = new Button("Load All Mock Data", e -> loadAllMockData());
        loadAllButton.setWidthFull();
        
        Button loadPartsButton = new Button("Load Mock Parts", e -> loadMockParts());
        loadPartsButton.setWidthFull();
        
        Button loadSupplierPartsButton = new Button("Load Mock Supplier Parts", 
            e -> loadMockSupplierParts());
        loadSupplierPartsButton.setWidthFull();
        
        Button loadSupersessionsButton = new Button("Load Mock Supersessions", 
            e -> loadMockSupersessions());
        loadSupersessionsButton.setWidthFull();
        
        add(header, description, statusMessage, 
            loadAllButton, loadPartsButton, loadSupplierPartsButton, loadSupersessionsButton);
        
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.START);
    }
    
    private void updateStatus(String message, boolean isError) {
        statusMessage.setText(message);
        statusMessage.getStyle().setColor(isError ? 
            "var(--lumo-error-text-color)" : "var(--lumo-success-text-color)");
        
        Notification.show(message, 3000, 
            isError ? Notification.Position.MIDDLE : Notification.Position.BOTTOM_CENTER);
    }
    
    private void loadAllMockData() {
        try {
            loadMockParts();
            loadMockSupplierParts();
            loadMockSupersessions();
            updateStatus("All mock data loaded successfully", false);
        } catch (Exception e) {
            updateStatus("Error loading all mock data: " + e.getMessage(), true);
        }
    }
    
    private void loadMockParts() {
        try {
            dummyDataService.getDummyParts().forEach(part -> {
                try {
                    partService.create(part);
                } catch (Exception e) {
                    // Ignore duplicates
                }
            });
            updateStatus("Mock parts loaded successfully", false);
        } catch (Exception e) {
            updateStatus("Error loading mock parts: " + e.getMessage(), true);
        }
    }
    
    private void loadMockSupplierParts() {
        try {
            dummyDataService.getDummySupplierParts().forEach(supplierPart -> {
                try {
                    supplierPartService.create(supplierPart);
                } catch (Exception e) {
                    // Ignore duplicates
                }
            });
            updateStatus("Mock supplier parts loaded successfully", false);
        } catch (Exception e) {
            updateStatus("Error loading mock supplier parts: " + e.getMessage(), true);
        }
    }
    
    private void loadMockSupersessions() {
        try {
            dummyDataService.getDummySupersessions().forEach(supersession -> {
                try {
                    partSupersessionService.create(supersession);
                } catch (Exception e) {
                    // Ignore duplicates
                }
            });
            updateStatus("Mock supersessions loaded successfully", false);
        } catch (Exception e) {
            updateStatus("Error loading mock supersessions: " + e.getMessage(), true);
        }
    }
}
