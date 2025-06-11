package com.example.vaadindashboard.views.sage;

import com.example.vaadindashboard.views.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@PageTitle("Sage Sync | Auto Parts Management")
@Route(value = "sage-sync", layout = MainLayout.class)
public class SageSyncView extends VerticalLayout {
    
    private final Grid<SyncLog> syncGrid = new Grid<>(SyncLog.class, false);
    private ProgressBar syncProgress = new ProgressBar();
    private Button syncNowBtn;
    
    public SageSyncView() {
        addClassName("sage-sync-view");
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        
        add(createHeader(), createSyncControls(), createSyncGrid());
        updateSyncStatus();
    }
    
    private Component createHeader() {
        H2 header = new H2("Sage Integration");
        header.addClassName("view-header");
        return header;
    }
    
    private Component createSyncControls() {
        HorizontalLayout controls = new HorizontalLayout();
        controls.setWidthFull();
        controls.setPadding(true);
        controls.setSpacing(true);
        
        // Sync type selector
        Select<String> syncType = new Select<>();
        syncType.setLabel("Sync Type");
        syncType.setItems("Products", "Customers", "Suppliers", "Invoices");
        syncType.setValue("Products");
        
        // Sync button
        syncNowBtn = new Button("Sync Now", new Icon(VaadinIcon.REFRESH));
        syncNowBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        syncNowBtn.addClickListener(e -> startSync(syncType.getValue()));
        
        // Last sync info
        // Add last sync timestamp here
        
        controls.add(syncType, syncNowBtn);
        controls.expand(syncType);
        
        // Progress bar
        syncProgress.setIndeterminate(false);
        syncProgress.setVisible(false);
        
        VerticalLayout layout = new VerticalLayout(controls, syncProgress);
        layout.setPadding(false);
        layout.setSpacing(true);
        
        return layout;
    }
    
    private Component createSyncGrid() {
        syncGrid.addColumn(SyncLog::getTimestamp).setHeader("Timestamp").setAutoWidth(true);
        syncGrid.addColumn(SyncLog::getType).setHeader("Type").setAutoWidth(true);
        syncGrid.addColumn(SyncLog::getStatus).setHeader("Status").setAutoWidth(true);
        syncGrid.addColumn(SyncLog::getDetails).setHeader("Details").setAutoWidth(true);
        
        // Add sample data (replace with actual sync logs from your database)
        syncGrid.setItems(
            new SyncLog("2023-06-11 14:30:22", "Products", "Completed", "100 items synced"),
            new SyncLog("2023-06-11 10:15:45", "Customers", "Completed", "42 customers synced"),
            new SyncLog("2023-06-10 16:22:10", "Products", "Failed", "Connection timeout")
        );
        
        syncGrid.setHeight("400px");
        return syncGrid;
    }
    
    private void startSync(String syncType) {
        syncNowBtn.setEnabled(false);
        syncProgress.setVisible(true);
        syncProgress.setIndeterminate(true);
        
        // TODO: Implement actual Sage API sync logic here
        // This is a mock implementation
        new Thread(() -> {
            try {
                // Simulate API call delay
                Thread.sleep(3000);
                
                getUI().ifPresent(ui -> ui.access(() -> {
                    // Add log entry
                    SyncLog log = new SyncLog(
                        java.time.LocalDateTime.now().toString(),
                        syncType,
                        "Completed",
                        "Sync completed successfully"
                    );
                    syncGrid.getListDataView().addItem(log);
                    
                    syncNowBtn.setEnabled(true);
                    syncProgress.setVisible(false);
                    updateSyncStatus();
                }));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }
    
    private void updateSyncStatus() {
        // TODO: Implement actual status check
        // Update UI based on current sync status
    }
    
    // Inner class for sync logs
    public static class SyncLog {
        private final String timestamp;
        private final String type;
        private final String status;
        private final String details;
        
        public SyncLog(String timestamp, String type, String status, String details) {
            this.timestamp = timestamp;
            this.type = type;
            this.status = status;
            this.details = details;
        }
        
        // Getters
        public String getTimestamp() { return timestamp; }
        public String getType() { return type; }
        public String getStatus() { return status; }
        public String getDetails() { return details; }
    }
}
