package com.example.vaadindashboard.views.parts;

import com.example.vaadindashboard.model.Part;
import com.example.vaadindashboard.service.PartService;
import com.example.vaadindashboard.views.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.icon.Icon;
import java.time.format.DateTimeFormatter;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.contextmenu.ContextMenu;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import com.example.vaadindashboard.util.ExcelHelperNew;
import org.springframework.data.domain.Pageable;
import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@PageTitle("Parts | Auto Parts Management")
@Route(value = "parts", layout = MainLayout.class)
public class PartsView extends VerticalLayout {
    
    private final PartService partService;
    private static final Logger logger = Logger.getLogger(PartsView.class.getName());
    private final Grid<Part> grid = new Grid<>(Part.class);
    private final TextField filterText = new TextField();
    private final PartEditorDialog editorDialog;
    private final ExcelUploader excelUploader;
    private final Button exportButton;
    
    public PartsView(PartService partService) {
        this.partService = partService;
        this.editorDialog = new PartEditorDialog(new Part(), true);
        
        // Initialize Excel uploader
        final com.vaadin.flow.component.UI ui = com.vaadin.flow.component.UI.getCurrent();
        this.excelUploader = new ExcelUploader(inputStream -> {
            
            try (inputStream) {
                List<Part> parts = ExcelHelperNew.excelToParts(inputStream);
                partService.saveAll(parts);
                ui.access(() -> {
                    updateList();
                    Notification.show("Successfully imported " + parts.size() + " parts", 3000,
                            Notification.Position.TOP_END)
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                });
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Error importing parts", e);
                ui.access(() -> {
                    Notification.show("Error importing parts: " + e.getMessage(), 5000,
                            Notification.Position.TOP_END)
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
                });
            }
        });
        
        // Initialize export button
        this.exportButton = new Button("Export to Excel", new Icon(VaadinIcon.DOWNLOAD_ALT));
        exportButton.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        exportButton.addClickListener(e -> exportToExcel());
        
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
        grid.removeAllColumns();
    
        // Part Information
        Grid.Column<Part> partNumberCol = grid.addColumn(Part::getPartNumber);
        partNumberCol.setHeader("Part Number");
        partNumberCol.setSortable(true);
        partNumberCol.setVisible(true);
    
        Grid.Column<Part> nameCol = grid.addColumn(Part::getName);
        nameCol.setHeader("Product Name");
        nameCol.setSortable(true);
        nameCol.setVisible(true);
    
        Grid.Column<Part> mfrPartNoCol = grid.addColumn(Part::getManufacturerPartNumber);
        mfrPartNoCol.setHeader("Manufacturer Part No");
        mfrPartNoCol.setSortable(true);
        mfrPartNoCol.setVisible(false);
    
        Grid.Column<Part> masterPartsPnCol = grid.addColumn(Part::getMasterPartsNumber);
        masterPartsPnCol.setHeader("Master Parts Number");
        masterPartsPnCol.setSortable(true);
        masterPartsPnCol.setVisible(false);
    
        Grid.Column<Part> masterPartsCostCol = grid.addColumn(part ->
            part.getMasterPartsCost() != null ? String.format("$%,.2f", part.getMasterPartsCost()) : "");
        masterPartsCostCol.setHeader("Master Parts Cost");
        masterPartsCostCol.setSortable(true);
        masterPartsCostCol.setVisible(false);
    
        Grid.Column<Part> mpdPnCol = grid.addColumn(Part::getMpdNumber);
        mpdPnCol.setHeader("MPD Number");
        mpdPnCol.setSortable(true);
        mpdPnCol.setVisible(false);
    
        Grid.Column<Part> mpdCostCol = grid.addColumn(part ->
            part.getMpdCost() != null ? String.format("$%,.2f", part.getMpdCost()) : "");
        mpdCostCol.setHeader("MPD Cost");
        mpdCostCol.setSortable(true);
        mpdCostCol.setVisible(false);
    
        Grid.Column<Part> doverPnCol = grid.addColumn(Part::getDoverNumber);
        doverPnCol.setHeader("Dover Number");
        doverPnCol.setSortable(true);
        doverPnCol.setVisible(false);
    
        Grid.Column<Part> doverCostCol = grid.addColumn(part ->
            part.getDoverCost() != null ? String.format("$%,.2f", part.getDoverCost()) : "");
        doverCostCol.setHeader("Dover Cost");
        doverCostCol.setSortable(true);
        doverCostCol.setVisible(false);
    
        Grid.Column<Part> activeCol = grid.addColumn(part ->
            Boolean.TRUE.equals(part.isActive()) ? "Yes" : "No");
        activeCol.setHeader("Active");
        activeCol.setSortable(true);
        activeCol.setVisible(false);
    
        Grid.Column<Part> categoryCol = grid.addColumn(Part::getCategory);
        categoryCol.setHeader("Category");
        categoryCol.setSortable(true);
        categoryCol.setVisible(false);
    
        Grid.Column<Part> supportStartDateCol = grid.addColumn(part ->
            part.getSupportStartDate() != null ? part.getSupportStartDate().format(DateTimeFormatter.ISO_LOCAL_DATE) : "");
        supportStartDateCol.setHeader("Support Start Date");
        supportStartDateCol.setSortable(true);
        supportStartDateCol.setVisible(false);
    
        Grid.Column<Part> supportExpiryDateCol = grid.addColumn(part ->
            part.getSupportEndDate() != null ? part.getSupportEndDate().format(DateTimeFormatter.ISO_LOCAL_DATE) : "");
        supportExpiryDateCol.setHeader("Support End Date");
        supportExpiryDateCol.setSortable(true);
        supportExpiryDateCol.setVisible(false);
    
        Grid.Column<Part> salesEndDateCol = grid.addColumn(part ->
            part.getSalesEndDate() != null ? part.getSalesEndDate().format(DateTimeFormatter.ISO_LOCAL_DATE) : "");
        salesEndDateCol.setHeader("Sales End Date");
        salesEndDateCol.setSortable(true);
        salesEndDateCol.setVisible(false);
    
        Grid.Column<Part> manufacturerCol = grid.addColumn(Part::getManufacturer);
        manufacturerCol.setHeader("Manufacturer");
        manufacturerCol.setSortable(true);
        manufacturerCol.setVisible(false);
    
        Grid.Column<Part> vendorNameCol = grid.addColumn(Part::getVendor);
        vendorNameCol.setHeader("Vendor");
        vendorNameCol.setSortable(true);
        vendorNameCol.setVisible(false);
    
        Grid.Column<Part> websiteCol = grid.addColumn(Part::getWebsite);
        websiteCol.setHeader("Website");
        websiteCol.setSortable(true);
        websiteCol.setVisible(false);
    
        Grid.Column<Part> vendorPartNoCol = grid.addColumn(Part::getVendorPartNumber);
        vendorPartNoCol.setHeader("Vendor Part Number");
        vendorPartNoCol.setSortable(true);
        vendorPartNoCol.setVisible(false);
    
        Grid.Column<Part> productSheetCol = grid.addColumn(Part::getProductSheetUrl);
        productSheetCol.setHeader("Product Sheet");
        productSheetCol.setSortable(false);
        productSheetCol.setVisible(false);
    
        Grid.Column<Part> serialNoCol = grid.addColumn(Part::getSerialNumber);
        serialNoCol.setHeader("Serial Number");
        serialNoCol.setSortable(true);
        serialNoCol.setVisible(false);
    
        Grid.Column<Part> modifiedTimeCol = grid.addColumn(part ->
            part.getUpdatedAt() != null ? part.getUpdatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "");
        modifiedTimeCol.setHeader("Last Modified");
        modifiedTimeCol.setSortable(true);
        modifiedTimeCol.setVisible(false);
    
        Grid.Column<Part> glAccountCol = grid.addColumn(Part::getGlAccount);
        glAccountCol.setHeader("GL Account");
        glAccountCol.setSortable(true);
        glAccountCol.setVisible(false);
    
        Grid.Column<Part> createdTimeCol = grid.addColumn(part ->
            part.getCreatedAt() != null ? part.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "");
        createdTimeCol.setHeader("Created On");
        createdTimeCol.setSortable(true);
        createdTimeCol.setVisible(false);
    
        Grid.Column<Part> createdByCol = grid.addColumn(Part::getCreatedBy);
        createdByCol.setHeader("Created By");
        createdByCol.setSortable(true);
        createdByCol.setVisible(false);
    
        Grid.Column<Part> relationCol = grid.addColumn(Part::getRelation);
        relationCol.setHeader("Relation");
        relationCol.setSortable(true);
        relationCol.setVisible(false);
    
        Grid.Column<Part> dimensionsCol = grid.addColumn(Part::getDimensions);
        dimensionsCol.setHeader("Dimensions");
        dimensionsCol.setSortable(true);
        dimensionsCol.setVisible(false);
    
        Grid.Column<Part> brakeDiscSpecCol = grid.addColumn(Part::getBrakeDiscSpec);
        brakeDiscSpecCol.setHeader("Brake Disc Spec");
        brakeDiscSpecCol.setSortable(true);
        brakeDiscSpecCol.setVisible(false);
    
        Grid.Column<Part> weightCol = grid.addColumn(part ->
            part.getWeight() != null ? String.format("%.2f kg", part.getWeight()) : "");
        weightCol.setHeader("Weight");
        weightCol.setSortable(true);
        weightCol.setVisible(false);
    
        Grid.Column<Part> vehicleModelCol = grid.addColumn(Part::getVehicleModel);
        vehicleModelCol.setHeader("Vehicle Model");
        vehicleModelCol.setSortable(true);
        vehicleModelCol.setVisible(false);
    
        Grid.Column<Part> unitPriceCol = grid.addColumn(part ->
            part.getPrice() != null ? String.format("$%,.2f", part.getPrice()) : "");
        unitPriceCol.setHeader("Unit Price");
        unitPriceCol.setSortable(true);
        unitPriceCol.setVisible(false);
    
        Grid.Column<Part> commissionRateCol = grid.addColumn(part ->
            part.getCommissionRate() != null ? String.format("%.2f%%", part.getCommissionRate()) : "");
        commissionRateCol.setHeader("Commission Rate");
        commissionRateCol.setSortable(true);
        commissionRateCol.setVisible(false);
    
        Grid.Column<Part> taxClassCol = grid.addColumn(Part::getTaxClass);
        taxClassCol.setHeader("Tax Class");
        taxClassCol.setSortable(true);
        taxClassCol.setVisible(false);
    
        Grid.Column<Part> costPriceCol = grid.addColumn(part ->
            part.getCostPrice() != null ? String.format("$%,.2f", part.getCostPrice()) : "");
        costPriceCol.setHeader("Cost Price");
        costPriceCol.setSortable(true);
        costPriceCol.setVisible(false);
    
        Grid.Column<Part> usdCol = grid.addColumn(part ->
            Boolean.TRUE.equals(part.getUsd()) ? "Yes" : "No");
        usdCol.setHeader("USD");
        usdCol.setSortable(true);
        usdCol.setVisible(false);
    
        Grid.Column<Part> usageUnitCol = grid.addColumn(Part::getUsageUnit);
        usageUnitCol.setHeader("Usage Unit");
        usageUnitCol.setSortable(true);
        usageUnitCol.setVisible(false);
    
        Grid.Column<Part> qtyPerUnitCol = grid.addColumn(Part::getQuantityPerUnit);
        qtyPerUnitCol.setHeader("Qty/Unit");
        qtyPerUnitCol.setSortable(true);
        qtyPerUnitCol.setVisible(false);
    
        Grid.Column<Part> qtyInStockCol = grid.addColumn(Part::getQuantityInStock);
        qtyInStockCol.setHeader("Qty in Stock");
        qtyInStockCol.setSortable(true);
        qtyInStockCol.setVisible(true);
    
        Grid.Column<Part> reorderLevelCol = grid.addColumn(Part::getReorderLevel);
        reorderLevelCol.setHeader("Reorder Level");
        reorderLevelCol.setSortable(true);
        reorderLevelCol.setVisible(false);
    
        Grid.Column<Part> handlerCol = grid.addColumn(Part::getHandler);
        handlerCol.setHeader("Handler");
        handlerCol.setSortable(true);
        handlerCol.setVisible(false);
    
        Grid.Column<Part> qtyInDemandCol = grid.addColumn(Part::getQuantityInDemand);
        qtyInDemandCol.setHeader("Qty in Demand");
        qtyInDemandCol.setSortable(true);
        qtyInDemandCol.setVisible(false);
    
        Grid.Column<Part> divisibleCol = grid.addColumn(part ->
            Boolean.TRUE.equals(part.getDivisible()) ? "Yes" : "No");
        divisibleCol.setHeader("Divisible");
        divisibleCol.setSortable(true);
        divisibleCol.setVisible(false);
    
        Grid.Column<Part> productImageCol = grid.addColumn(Part::getImageUrl);
        productImageCol.setHeader("Product Image");
        productImageCol.setSortable(false);
        productImageCol.setVisible(false);
    
        Grid.Column<Part> descriptionCol = grid.addColumn(Part::getDescription);
        descriptionCol.setHeader("Description");
        descriptionCol.setSortable(true);
        descriptionCol.setVisible(false);
    
        Grid.Column<Part> uniqueIdCol = grid.addColumn(Part::getUniqueIdentifier);
        uniqueIdCol.setHeader("Unique ID");
        uniqueIdCol.setSortable(true);
        uniqueIdCol.setVisible(false);
    
        // Action Buttons
        Grid.Column<Part> actionsCol = grid.addComponentColumn(part -> {
            HorizontalLayout buttons = new HorizontalLayout();
            buttons.setSpacing(true);
    
            Button editButton = new Button("", new Icon(VaadinIcon.EDIT));
            editButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            editButton.addClickListener(e -> editPart(part));
            editButton.setAriaLabel("Edit");
    
            Button deleteButton = new Button("", new Icon(VaadinIcon.TRASH));
            deleteButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
            deleteButton.addClickListener(e -> deletePart(part));
            deleteButton.setAriaLabel("Delete");
    
            buttons.add(editButton, deleteButton);
            return buttons;
        });
        actionsCol.setHeader("Actions");
        actionsCol.setWidth("120px");
        actionsCol.setFlexGrow(0);
    
        // Configure column resizing and auto-width
        grid.getColumns().forEach(col -> {
            col.setAutoWidth(true);
            col.setResizable(true);
        });
    }
    

    private Component getToolbar() {
        filterText.setPlaceholder("Search parts...");
        filterText.setClearButtonVisible(true);
        filterText.setValueChangeMode(ValueChangeMode.LAZY);
        filterText.setPrefixComponent(VaadinIcon.SEARCH.create());
        filterText.setWidth("300px");
        filterText.addValueChangeListener(e -> updateList());

        Button addButton = new Button("Add Part", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(click -> addPart());
        
        Button importButton = new Button("Import", VaadinIcon.UPLOAD.create());
        importButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        importButton.addClickListener(click -> showImportDialog());
        
        // Create column toggle button with icon
        Button columnToggle = new Button("Columns", VaadinIcon.ELLIPSIS_DOTS_V.create());
        columnToggle.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        
        // Create column toggle context menu
        ContextMenu columnMenu = new ContextMenu(columnToggle);
        columnMenu.setOpenOnClick(true);
        
        // Add menu items for each column
        grid.getColumns().forEach(column -> {
            String columnName = column.getHeaderText();
            if (columnName != null && !columnName.isEmpty()) {
                MenuItem menuItem = columnMenu.addItem(columnName, e -> {
                    column.setVisible(!column.isVisible());
                });
                menuItem.setCheckable(true);
                menuItem.setChecked(column.isVisible());
            }
        });
        
        var toolbar = new HorizontalLayout();
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.CENTER);
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.addClassNames("py-0", "px-m");
        
        // Left side - search
        toolbar.add(filterText);
        
        // Right side - actions
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);
        actions.setAlignItems(Alignment.CENTER);
        
        actions.add(columnToggle, importButton, exportButton, addButton);
        toolbar.add(actions);
        toolbar.setFlexGrow(1, filterText);
        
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
    
    // Column toggle menu is now created inline in the getToolbar method
    
    private void updateList() {
        grid.setItems(partService.search(filterText.getValue(), Pageable.unpaged()).getContent());
    }
    
    private void exportToExcel() {
        try {
            List<Part> parts = partService.search(filterText.getValue(), Pageable.unpaged()).getContent();
            if (parts.isEmpty()) {
                Notification.show("No parts to export", 3000, Notification.Position.MIDDLE);
                return;
            }
            
            // Generate Excel file
            byte[] excelData = ExcelHelperNew.partsToExcel(parts).readAllBytes();
            
            // Create a stream resource with the Excel data
            StreamResource resource = new StreamResource("parts_export_" + java.time.LocalDate.now() + ".xlsx", 
                () -> new ByteArrayInputStream(excelData));
            resource.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            
            // Create a temporary anchor element to trigger the download
            Anchor downloadLink = new Anchor(resource, "");
            downloadLink.setId("export-download-link");
            downloadLink.getElement().setAttribute("download", true);
            
            // Add the anchor to the UI and click it programmatically
            getElement().appendChild(downloadLink.getElement());
            getUI().ifPresent(ui -> {
                ui.getPage().executeJs(
                    "document.getElementById('export-download-link').click();" +
                    "setTimeout(() => { " +
                    "  var elem = document.getElementById('export-download-link');" +
                    "  if (elem) elem.parentNode.removeChild(elem);" +
                    "}, 1000);"
                );
            });
            
            Notification.show("Exported " + parts.size() + " parts to Excel", 3000, Notification.Position.BOTTOM_END);
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error exporting parts to Excel", e);
            Notification.show("Error exporting parts: " + e.getMessage(), 5000, Notification.Position.MIDDLE)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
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
