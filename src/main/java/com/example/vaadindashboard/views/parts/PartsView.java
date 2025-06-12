package com.example.vaadindashboard.views.parts;

import com.example.vaadindashboard.model.Part;
import com.example.vaadindashboard.service.PartService;
import com.example.vaadindashboard.views.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import com.vaadin.flow.component.icon.Icon;
import com.example.vaadindashboard.util.ExcelHelper;
import org.springframework.data.domain.Pageable;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;

@PageTitle("Parts | Auto Parts Management")
@Route(value = "parts", layout = MainLayout.class)
public class PartsView extends VerticalLayout {
    
    private final PartService partService;
    private final Grid<Part> grid = new Grid<>(Part.class);
    private final TextField filterText = new TextField();
    private final PartEditorDialog editorDialog;
    private final ExcelUploader excelUploader;
    
    public PartsView(PartService partService) {
        this.partService = partService;
        this.editorDialog = new PartEditorDialog(new Part(), true);
        
        // Initialize Excel uploader
        this.excelUploader = new ExcelUploader(inputStream -> {
            try (inputStream) {
                List<Part> parts = ExcelHelper.excelToParts(inputStream);
                partService.saveAll(parts);
                updateList();
                Notification.show("Successfully imported " + parts.size() + " parts", 3000, 
                    Notification.Position.TOP_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (Exception e) {
                Notification.show("Error importing parts: " + e.getMessage(), 5000, 
                    Notification.Position.TOP_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        
        addClassName("parts-view");
        setSizeFull();
        
        configureGrid();
        configureEditorDialog();
        add(getToolbar(), getContent());
        updateList();
    }
    
    private void configureGrid() {
        grid.addClassNames("parts-grid");
        grid.setSizeFull();
        
        // Configure columns
        grid.removeAllColumns();
        grid.addColumn(Part::getPartNumber).setHeader("Part Number").setSortable(true);
        grid.addColumn(Part::getName).setHeader("Name").setSortable(true);
        grid.addColumn(Part::getDescription).setHeader("Description").setSortable(true);
        grid.addColumn(part -> part.getPrice() != null ? part.getPrice().toString() : "").setHeader("Price").setSortable(true);
        grid.addColumn(Part::getQuantityInStock).setHeader("Qty in Stock").setSortable(true);
        
        // Add action buttons
        grid.addComponentColumn(part -> {
            Button editButton = new Button("Edit");
            editButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
            editButton.addClickListener(e -> editPart(part));
            return editButton;
        }).setHeader("");
        
        grid.addComponentColumn(part -> {
            Button deleteButton = new Button("Delete");
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            deleteButton.addClickListener(e -> deletePart(part));
            return deleteButton;
        }).setHeader("");

        grid.getColumns().forEach(col -> col.setAutoWidth(true));
    }

    private Component getToolbar() {
        filterText.setPlaceholder("Filter by name or part number...");
        filterText.setClearButtonVisible(true);
        filterText.setValueChangeMode(ValueChangeMode.LAZY);
        filterText.addValueChangeListener(e -> updateList());

        Button addButton = new Button("Add Part");
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(click -> addPart());

        Button importButton = new Button("Import Excel", new Icon(VaadinIcon.UPLOAD));
        importButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        importButton.addClickListener(click -> showImportDialog());

        var toolbar = new HorizontalLayout(filterText);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassNames("py-0", "px-m");

        var buttonLayout = new HorizontalLayout(importButton, addButton);
        buttonLayout.setSpacing(true);

        toolbar.add(buttonLayout);

        return toolbar;
    }

    private void showImportDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Import Parts from Excel");

        dialog.add(excelUploader);

        Button cancelButton = new Button("Close", e -> dialog.close());
        dialog.getFooter().add(cancelButton);

        dialog.setWidth("600px");
        dialog.open();
    }

    private Component getContent() {
        HorizontalLayout content = new HorizontalLayout(grid);
        content.setFlexGrow(2, grid);
        content.addClassName("content");
        content.setSizeFull();
        return content;
    }
    
    private void updateList() {
        grid.setItems(partService.search(filterText.getValue(), Pageable.unpaged()).getContent());
    }
    
    private void configureEditorDialog() {
        editorDialog.addSaveListener(e -> {
            try {
                Part part = e.getPart();
                if (editorDialog.isNew) {
                    partService.create(part);
                    showNotification("Part created successfully");
                } else {
                    partService.update(part.getId(), part);
                    showNotification("Part updated successfully");
                }
                updateList();
            } catch (Exception ex) {
                showError("Error saving part: " + ex.getMessage());
            }
        });
        
        editorDialog.addDeleteListener(e -> {
            try {
                partService.delete(e.getPart().getId());
                showNotification("Part deleted successfully");
                updateList();
            } catch (Exception ex) {
                showError("Error deleting part: " + ex.getMessage());
            }
        });
    }
    
    private void addPart() {
        editorDialog.setPart(new Part());
        editorDialog.isNew = true;
        editorDialog.open();
    }
    
    private void editPart(Part part) {
        editorDialog.setPart(part);
        editorDialog.isNew = false;
        editorDialog.open();
    }
    
    private void deletePart(Part part) {
        ConfirmDialog confirmDialog = new ConfirmDialog();
        confirmDialog.setHeader("Delete Part");
        confirmDialog.setText("Are you sure you want to delete " + part.getName() + "?");
        confirmDialog.setCancelable(true);
        
        confirmDialog.setConfirmButton("Delete", e -> {
            try {
                partService.delete(part.getId());
                showNotification("Part deleted successfully");
                updateList();
            } catch (Exception ex) {
                showError("Error deleting part: " + ex.getMessage());
            }
        });
        
        confirmDialog.open();
    }
    
    private void showNotification(String message) {
        Notification notification = new Notification(
            message,
            3000,
            Notification.Position.TOP_END
        );
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        notification.open();
    }
    
    private void showError(String message) {
        Notification notification = new Notification(
            message,
            5000,
            Notification.Position.TOP_END
        );
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
        notification.open();
    }
}
