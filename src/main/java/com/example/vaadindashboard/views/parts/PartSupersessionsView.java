package com.example.vaadindashboard.views.parts;

import com.example.vaadindashboard.model.Part;
import com.example.vaadindashboard.model.PartSupersession;
import com.example.vaadindashboard.service.PartService;
import com.example.vaadindashboard.service.PartSupersessionService;
import com.example.vaadindashboard.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.data.domain.PageRequest;

@PageTitle("Part Supersessions | Auto Parts Management")
@Route(value = "parts/supersessions", layout = MainLayout.class)
public class PartSupersessionsView extends VerticalLayout {

    private final PartSupersessionService supersessionService;
    private final PartService partService;
    private final Grid<PartSupersession> grid = new Grid<>(PartSupersession.class, false);

    public PartSupersessionsView(PartSupersessionService supersessionService, PartService partService) {
        this.supersessionService = supersessionService;
        this.partService = partService;
        
        addClassName("part-supersessions-view");
        setSizeFull();
        
        configureGrid();
        add(
            new H2("Part Supersessions"),
            createToolbar(),
            grid
        );
        
        updateList();
    }
    
    private void configureGrid() {
        grid.addClassName("part-supersessions-grid");
        grid.setSizeFull();
        
        grid.addColumn(ps -> ps.getPart().getPartNumber()).setHeader("Current Part");
        grid.addColumn(ps -> ps.getPart().getName()).setHeader("Description");
        grid.addColumn(ps -> ps.getSupersededPart().getPartNumber()).setHeader("Superseded Part");
        grid.addColumn(PartSupersession::getReason).setHeader("Reason");
        grid.addColumn(ps -> ps.getEffectiveDate() != null ? 
            ps.getEffectiveDate().toLocalDate().toString() : "").setHeader("Effective Date");
        
        grid.getColumns().forEach(col -> col.setAutoWidth(true));
    }
    
    private HorizontalLayout createToolbar() {
        Button addButton = new Button("Add Supersession");
        addButton.addClickListener(e -> showSupersessionDialog());
        
        HorizontalLayout toolbar = new HorizontalLayout(addButton);
        toolbar.addClassName("toolbar");
        return toolbar;
    }
    
    private Select<Part> currentPartSelect;
    private Select<Part> supersededPartSelect;
    
    private void showSupersessionDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Add New Supersession");
        
        currentPartSelect = new Select<>();
        currentPartSelect.setLabel("Current Part");
        currentPartSelect.setItemLabelGenerator(part -> part.getPartNumber() + " - " + part.getName());
        currentPartSelect.setRequiredIndicatorVisible(true);
        
        supersededPartSelect = new Select<>();
        supersededPartSelect.setLabel("Superseded Part");
        supersededPartSelect.setItemLabelGenerator(part -> part.getPartNumber() + " - " + part.getName());
        supersededPartSelect.setRequiredIndicatorVisible(true);
        
        // Update available parts when current part changes
        currentPartSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                // Filter out the currently selected part from superseded parts
                supersededPartSelect.setItems(partService.findAll().stream()
                    .filter(part -> !part.getId().equals(e.getValue().getId()))
                    .toList());
            } else {
                supersededPartSetItems();
            }
        });
        
        // Update available parts when superseded part changes
        supersededPartSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                // Filter out the currently selected superseded part from current parts
                currentPartSelect.setItems(partService.findAll().stream()
                    .filter(part -> !part.getId().equals(e.getValue().getId()))
                    .toList());
            } else {
                currentPartSetItems();
            }
        });
        
        currentPartSetItems();
        supersededPartSetItems();
        
        TextField reasonField = new TextField("Reason");
        reasonField.setRequired(true);
        reasonField.setErrorMessage("Please enter a reason");
        
        Button saveButton = new Button("Save", e -> {
            // Clear previous validation
            currentPartSelect.setInvalid(false);
            supersededPartSelect.setInvalid(false);
            reasonField.setInvalid(false);
            
            boolean isValid = true;
            
            // Validate fields
            if (currentPartSelect.getValue() == null) {
                currentPartSelect.setErrorMessage("Please select a current part");
                currentPartSelect.setInvalid(true);
                isValid = false;
            }
            
            if (supersededPartSelect.getValue() == null) {
                supersededPartSelect.setErrorMessage("Please select a superseded part");
                supersededPartSelect.setInvalid(true);
                isValid = false;
            }
            
            if (reasonField.getValue() == null || reasonField.getValue().isBlank()) {
                reasonField.setErrorMessage("Please enter a reason");
                reasonField.setInvalid(true);
                isValid = false;
            }
            
            // Additional validation for same part selected
            if (currentPartSelect.getValue() != null && supersededPartSelect.getValue() != null &&
                currentPartSelect.getValue().getId().equals(supersededPartSelect.getValue().getId())) {
                currentPartSelect.setErrorMessage("A part cannot supersede itself");
                supersededPartSelect.setErrorMessage("A part cannot supersede itself");
                currentPartSelect.setInvalid(true);
                supersededPartSelect.setInvalid(true);
                isValid = false;
            }
            
            if (!isValid) {
                return;
            }
            
            Part currentPart = currentPartSelect.getValue();
            Part supersededPart = supersededPartSelect.getValue();
            String reason = reasonField.getValue();
            
            try {
                PartSupersession supersession = new PartSupersession();
                supersession.setPart(currentPart);
                supersession.setSupersededPart(supersededPart);
                supersession.setReason(reason);
                supersession.setEffectiveDate(java.time.LocalDateTime.now());
                
                supersessionService.create(supersession);
                updateList();
                dialog.close();
            } catch (IllegalArgumentException ex) {
                // Handle the case where a part tries to supersede itself (should be caught by client-side validation)
                if (ex.getMessage().contains("cannot supersede itself")) {
                    currentPartSelect.setErrorMessage("A part cannot supersede itself");
                    supersededPartSelect.setErrorMessage("A part cannot supersede itself");
                    currentPartSelect.setInvalid(true);
                    supersededPartSelect.setInvalid(true);
                } else {
                    // For other validation errors from the service
                    currentPartSelect.setErrorMessage(ex.getMessage());
                    supersededPartSelect.setErrorMessage(ex.getMessage());
                    currentPartSelect.setInvalid(true);
                    supersededPartSelect.setInvalid(true);
                }
            }
        });
        
        Button cancelButton = new Button("Cancel", e -> dialog.close());
        
        dialog.add(
            new VerticalLayout(
                currentPartSelect,
                supersededPartSelect,
                reasonField
            ),
            new HorizontalLayout(saveButton, cancelButton)
        );
        
        dialog.open();
    }
    
    private void currentPartSetItems() {
        currentPartSelect.setItems(partService.findAll());
    }
    
    private void supersededPartSetItems() {
        supersededPartSelect.setItems(partService.findAll());
    }
    
    private void updateList() {
        grid.setItems(supersessionService.findAll(PageRequest.of(0, 100)).getContent());
    }
}
