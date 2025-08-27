package com.example.vaadindashboard.views.parts;

import com.example.vaadindashboard.exception.ResourceAlreadyExistsException;
import com.example.vaadindashboard.model.Part;
import com.example.vaadindashboard.model.PartSupersession;
import com.example.vaadindashboard.repository.PartSupersessionRepository;
import com.example.vaadindashboard.service.PartService;
import com.example.vaadindashboard.service.PartSupersessionService;
import com.example.vaadindashboard.views.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;

@PageTitle("Part Supersessions | Auto Parts Management")
@Route(value = "parts/supersessions", layout = MainLayout.class)
@Slf4j
public class PartSupersessionsView extends VerticalLayout {

    private final PartSupersessionService supersessionService;
    private final PartService partService;
    private final PartSupersessionRepository partSupersessionRepository;
    private final Grid<PartSupersessionDTO> grid = new Grid<>(PartSupersessionDTO.class, false);
    
    private ComboBox<Part> currentPartCombo;
    private ComboBox<Part> supersededPartCombo;
    private ListDataProvider<Part> currentPartDataProvider;
    private ListDataProvider<Part> supersededPartDataProvider;

    public PartSupersessionsView(PartSupersessionService supersessionService, 
                               PartService partService,
                               PartSupersessionRepository partSupersessionRepository) {
        this.supersessionService = supersessionService;
        this.partService = partService;
        this.partSupersessionRepository = partSupersessionRepository;
        
        addClassName("part-supersessions-view");
        setSizeFull();
        
        try {
            configureGrid();
            add(new H2("Part Supersessions"), createToolbar(), grid);
            updateList();
        } catch (Exception e) {
            Notification.show("Error initializing view: " + e.getMessage(), 5000, Notification.Position.MIDDLE);
            e.printStackTrace();
            add(new H2("Error loading Part Supersessions"));
        }
    }
    
    private void configureGrid() {
        grid.addClassName("part-supersessions-grid");
        grid.setSizeFull();
        
        grid.addColumn(PartSupersessionDTO::getPartNumber)
            .setHeader("Current Part")
            .setSortable(true);
            
        grid.addColumn(PartSupersessionDTO::getPartName)
            .setHeader("Description")
            .setSortable(true);
            
        grid.addColumn(PartSupersessionDTO::getSupersededPartNumber)
            .setHeader("Superseded Part")
            .setSortable(true);
            
        grid.addColumn(PartSupersessionDTO::getReason)
            .setHeader("Reason")
            .setSortable(true);
            
        grid.addColumn(dto -> dto.getEffectiveDate() != null ? 
            dto.getEffectiveDate().toLocalDate().toString() : "")
            .setHeader("Effective Date")
            .setSortable(true);
            
        // Add delete button column
        grid.addComponentColumn(supersession -> {
            Button deleteButton = new Button("Delete", VaadinIcon.TRASH.create());
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            deleteButton.addClickListener(e -> deleteSupersession(supersession));
            return deleteButton;
        }).setFlexGrow(0);
        
        grid.getColumns().forEach(col -> col.setAutoWidth(true));
        
        // Enable multi-sort
        grid.setMultiSort(true, Grid.MultiSortPriority.APPEND);
    }
    
    private HorizontalLayout createToolbar() {
        Button addButton = new Button("Add Supersession");
        addButton.addClickListener(e -> showSupersessionDialog());
        
        HorizontalLayout toolbar = new HorizontalLayout(addButton);
        toolbar.addClassName("toolbar");
        return toolbar;
    }
    
    private void showSupersessionDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Add New Supersession");
        dialog.setWidth("600px");

        try {
            List<Part> allParts = partService.findAll();
            currentPartCombo = new ComboBox<>("Current Part");
            currentPartCombo.setItemLabelGenerator(part -> part.getPartNumber() + " - " + part.getName());
            currentPartCombo.setClearButtonVisible(true);
            currentPartCombo.setAllowCustomValue(false);
            currentPartCombo.setRequired(true);
            currentPartCombo.setErrorMessage("Please select a current part");
            currentPartDataProvider = new ListDataProvider<>(allParts);
            currentPartCombo.setItems(currentPartDataProvider);

            supersededPartCombo = new ComboBox<>("Superseded Part");
            supersededPartCombo.setItemLabelGenerator(part -> part.getPartNumber() + " - " + part.getName());
            supersededPartCombo.setClearButtonVisible(true);
            supersededPartCombo.setAllowCustomValue(false);
            supersededPartCombo.setRequired(true);
            supersededPartCombo.setErrorMessage("Please select a superseded part");
            supersededPartDataProvider = new ListDataProvider<>(allParts);
            supersededPartCombo.setItems(supersededPartDataProvider);

        currentPartCombo.addValueChangeListener(e -> {
            Part selectedPart = e.getValue();
            if (selectedPart != null) {
                // Filter out the selected part from superseded parts
                supersededPartDataProvider.setFilter(part -> !part.getId().equals(selectedPart.getId()));
                
                // Check if this part is already superseded
                if (supersessionService.isPartSuperseded(selectedPart)) {
                    Notification.show("Warning: The selected current part is already marked as superseded by another part.", 
                        5000, Notification.Position.MIDDLE);
                }
            } else {
                supersededPartDataProvider.clearFilters();
            }
        });
        
        supersededPartCombo.addValueChangeListener(e -> {
            Part selectedPart = e.getValue();
            if (selectedPart != null) {
                // Filter out the selected part from current parts
                currentPartDataProvider.setFilter(part -> !part.getId().equals(selectedPart.getId()));
                
                // Check if this part already has supersessions
                List<Part> supersededParts = supersessionService.getAllSupersededParts(selectedPart);
                if (!supersededParts.isEmpty()) {
                    String message = String.format("Note: This part already supersedes %d other part(s).", supersededParts.size());
                    Notification.show(message, 5000, Notification.Position.MIDDLE);
                }
            } else {
                currentPartDataProvider.clearFilters();
            }
        });

        // Create part buttons with icons
        Button createCurrentPartBtn = new Button("Create New Part", VaadinIcon.PLUS.create(), 
            ev -> openPartEditorDialog(currentPartCombo));
        createCurrentPartBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        
        Button createSupersededPartBtn = new Button("Create New Part", VaadinIcon.PLUS.create(), 
            ev -> openPartEditorDialog(supersededPartCombo));
        createSupersededPartBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        // Reason field with character counter
        TextField reasonField = new TextField("Reason");
        reasonField.setRequired(true);
        reasonField.setMinLength(5);
        reasonField.setMaxLength(500);
        reasonField.setErrorMessage("Please enter a reason (5-500 characters)");
        reasonField.setHelperText("Explain why this part supersedes the other");
        reasonField.setWidthFull();

        // Form layout for better organization
        FormLayout formLayout = new FormLayout();
        formLayout.add(
            currentPartCombo, createCurrentPartBtn,
            supersededPartCombo, createSupersededPartBtn,
            reasonField
        );
        formLayout.setResponsiveSteps(
            new FormLayout.ResponsiveStep("0", 1),
            new FormLayout.ResponsiveStep("600px", 2)
        );
        formLayout.setColspan(reasonField, 2);
        
        // Action buttons
        Button saveButton = new Button("Save Supersession", VaadinIcon.CHECK.create());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        Button cancelButton = new Button("Cancel", VaadinIcon.CLOSE.create());
        cancelButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        
        HorizontalLayout buttonLayout = new HorizontalLayout(saveButton, cancelButton);
        buttonLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        buttonLayout.setWidthFull();
        
        // Add components to dialog
        dialog.add(formLayout, buttonLayout);
        
        // Save button action
        saveButton.addClickListener(e -> {
            // Reset validation
            currentPartCombo.setInvalid(false);
            supersededPartCombo.setInvalid(false);
            reasonField.setInvalid(false);
            
            // Validate form
            boolean isValid = true;
            
            if (currentPartCombo.isEmpty()) {
                currentPartCombo.setErrorMessage("Please select a current part");
                currentPartCombo.setInvalid(true);
                isValid = false;
            }
            
            if (supersededPartCombo.isEmpty()) {
                supersededPartCombo.setErrorMessage("Please select a superseded part");
                supersededPartCombo.setInvalid(true);
                isValid = false;
            }
            
            if (reasonField.isEmpty() || reasonField.getValue().trim().length() < 5) {
                reasonField.setErrorMessage("Please enter a reason (at least 5 characters)");
                reasonField.setInvalid(true);
                isValid = false;
            }
            
            Part currentPart = currentPartCombo.getValue();
            Part supersededPart = supersededPartCombo.getValue();
            
            if (currentPart != null && supersededPart != null) {
                if (currentPart.getId().equals(supersededPart.getId())) {
                    currentPartCombo.setErrorMessage("A part cannot supersede itself");
                    supersededPartCombo.setErrorMessage("A part cannot supersede itself");
                    currentPartCombo.setInvalid(true);
                    supersededPartCombo.setInvalid(true);
                    isValid = false;
                }
                
                // Check for existing supersession relationship
                if (partSupersessionRepository.existsByPartAndSupersededPart(currentPart, supersededPart)) {
                    Notification.show("This supersession relationship already exists", 5000, 
                        Notification.Position.MIDDLE);
                    isValid = false;
                }
            }
            
            if (!isValid) {
                return;
            }
            
            String reason = reasonField.getValue().trim();
            
            try {
                // Create and save the supersession
                PartSupersession supersession = PartSupersession.of(
                    currentPart, 
                    supersededPart, 
                    reason
                );
                
                PartSupersession savedSupersession = supersessionService.create(supersession);
                
                if (savedSupersession == null) {
                    throw new RuntimeException("Failed to create supersession: Service returned null");
                }
                
                // Show success message
                Notification.show(
                    String.format("Successfully created supersession from %s to %s", 
                        supersededPart.getPartNumber(), 
                        currentPart.getPartNumber()),
                    5000, 
                    Notification.Position.MIDDLE
                );
                
                // Update the grid and close the dialog
                updateList();
                dialog.close();
                
            } catch (IllegalArgumentException ex) {
                handleSupersessionError(ex, currentPartCombo, supersededPartCombo);
            } catch (ResourceAlreadyExistsException ex) {
                Notification.show("This supersession relationship already exists", 5000, 
                    Notification.Position.MIDDLE);
            } catch (Exception ex) {
                log.error("Error creating supersession", ex);
                Notification.show("Error creating supersession: " + ex.getMessage(), 
                    5000, Notification.Position.MIDDLE);
            }
        });

        // Cancel button action
        cancelButton.addClickListener(e -> dialog.close());
        
        // Open the dialog
        dialog.open();
        
        // Focus the first field when dialog opens
        currentPartCombo.focus();
    }
    
    private void deleteSupersession(PartSupersessionDTO supersession) {
        // Confirm before deleting
        ConfirmDialog confirmDialog = new ConfirmDialog(
            "Delete Supersession",
            String.format("Are you sure you want to delete the supersession from %s to %s?", 
                supersession.getSupersededPartNumber(), 
                supersession.getPartNumber()),
            "Delete",
            () -> {
                try {
                    supersessionService.deleteById(supersession.getId());
                    updateList();
                    Notification.show("Supersession deleted successfully", 3000, 
                        Notification.Position.MIDDLE);
                } catch (Exception e) {
                    log.error("Error deleting supersession", e);
                    Notification.show("Error deleting supersession: " + e.getMessage(), 
                        5000, Notification.Position.MIDDLE);
                }
            },
            "Cancel",
            () -> {}
        );
        confirmDialog.open();
    }
    
    private void openPartEditorDialog(ComboBox<Part> comboBox) {
        // Create a dialog for adding a new part
        Dialog partDialog = new Dialog();
        partDialog.setHeaderTitle("Create New Part");
        
        // Form fields for new part
        TextField partNumberField = new TextField("Part Number");
        partNumberField.setRequired(true);
        partNumberField.setErrorMessage("Part number is required");
        
        TextField nameField = new TextField("Name");
        nameField.setRequired(true);
        
        TextArea descriptionField = new TextArea("Description");
        
        // Form layout
        FormLayout formLayout = new FormLayout(partNumberField, nameField, descriptionField);
        formLayout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));
        
        // Buttons
        Button saveButton = new Button("Save", VaadinIcon.CHECK.create());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        Button cancelButton = new Button("Cancel", VaadinIcon.CLOSE.create());
        
        HorizontalLayout buttonLayout = new HorizontalLayout(saveButton, cancelButton);
        buttonLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        
        partDialog.add(formLayout, buttonLayout);
        
        // Save action
        saveButton.addClickListener(e -> {
            // Validate form
            if (partNumberField.isEmpty() || nameField.isEmpty()) {
                if (partNumberField.isEmpty()) partNumberField.setInvalid(true);
                if (nameField.isEmpty()) nameField.setInvalid(true);
                return;
            }
            
            try {
                // Create and save the new part
                Part newPart = new Part();
                newPart.setPartNumber(partNumberField.getValue().trim());
                newPart.setName(nameField.getValue().trim());
                newPart.setDescription(descriptionField.getValue() != null ? 
                    descriptionField.getValue().trim() : "");
                newPart.setActive(true);
                
                Part savedPart = partService.save(newPart);
                
                // Update the combo box
                comboBox.setValue(savedPart);
                
                // Close the dialog
                partDialog.close();
                
                // Show success message
                Notification.show("Part created successfully", 3000, 
                    Notification.Position.MIDDLE);
                
                // Refresh the parts list
                updateList();
                
            } catch (Exception ex) {
                log.error("Error creating part", ex);
                Notification.show("Error creating part: " + ex.getMessage(), 
                    5000, Notification.Position.MIDDLE);
            }
        });
        
        // Cancel action
        cancelButton.addClickListener(e -> partDialog.close());
        
        // Open the dialog
        partDialog.open();
        partNumberField.focus();
    }
    
    private void handleSupersessionError(Exception ex, ComboBox<Part> currentPartCombo, 
                                       ComboBox<Part> supersededPartCombo) {
        log.error("Error in supersession", ex);
        
        if (ex.getMessage() != null) {
            if (ex.getMessage().contains("circular reference")) {
                currentPartCombo.setErrorMessage("This would create a circular reference");
                supersededPartCombo.setErrorMessage("This would create a circular reference");
            } else if (ex.getMessage().contains("itself")) {
                currentPartCombo.setErrorMessage("A part cannot supersede itself");
                supersededPartCombo.setErrorMessage("A part cannot supersede itself");
            } else {
                currentPartCombo.setErrorMessage(ex.getMessage());
                supersededPartCombo.setErrorMessage(ex.getMessage());
            }
        } else {
            currentPartCombo.setErrorMessage("An error occurred");
            supersededPartCombo.setErrorMessage("An error occurred");
        }
        
        currentPartCombo.setInvalid(true);
        supersededPartCombo.setInvalid(true);
    }

    private void updateList() {
        try {
            grid.setItems(supersessionService.findAll(PageRequest.of(0, 1000)).getContent());
            // Refresh parts data in the dropdowns
            List<Part> allParts = partService.findAll();
            currentPartDataProvider = new ListDataProvider<>(allParts);
            supersededPartDataProvider = new ListDataProvider<>(allParts);
            
            if (currentPartCombo != null) {
                currentPartCombo.setItems(currentPartDataProvider);
            }
            if (supersededPartCombo != null) {
                supersededPartCombo.setItems(supersededPartDataProvider);
            }
        } catch (Exception e) {
            log.error("Error updating supersessions list", e);
            Notification.show("Error loading supersessions: " + e.getMessage(), 5000, Notification.Position.MIDDLE);
        }
    }
}