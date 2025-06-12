package com.example.vaadindashboard.views.dashboard;

import com.example.vaadindashboard.service.BackorderService;
import com.example.vaadindashboard.service.PartService;
import com.example.vaadindashboard.views.MainLayout;
import com.example.vaadindashboard.views.dashboard.components.InventoryCharts;
import com.example.vaadindashboard.views.dashboard.components.MetricCards;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.PermitAll;
import org.springframework.beans.factory.annotation.Autowired;

@PageTitle("Dashboard | Auto Parts Management")
@Route(value = "dashboard", layout = MainLayout.class)
@RouteAlias(value = "", layout = MainLayout.class)
@PermitAll
public class DashboardView extends VerticalLayout {
    
    private final BackorderService backorderService;
    private final PartService partService;
    
    @Autowired
    public DashboardView(BackorderService backorderService, PartService partService) {
        this.backorderService = backorderService;
        this.partService = partService;
        
        addClassName("dashboard-view");
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        
        add(createHeader(), createDashboardContent());
    }
    
    private Component createHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.addClassName("dashboard-header");
        header.setWidthFull();
        header.setPadding(true);
        header.setAlignItems(Alignment.CENTER);
        
        // Left side - Title
        VerticalLayout titleLayout = new VerticalLayout();
        titleLayout.setPadding(false);
        titleLayout.setSpacing(false);
        
        H2 title = new H2("Dashboard");
        title.addClassName("dashboard-title");
        title.getStyle()
            .set("margin", "0")
            .set("font-size", "var(--lumo-font-size-xxl)")
            .set("font-weight", "600");
            
        Span subtitle = new Span("Welcome back! Here's what's happening with your inventory.");
        subtitle.addClassName("dashboard-subtitle");
        subtitle.getStyle()
            .set("font-size", "var(--lumo-font-size-s)")
            .set("color", "var(--lumo-secondary-text-color)");
            
        titleLayout.add(title, subtitle);
        
        // Right side - Actions
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);
        actions.setAlignItems(Alignment.CENTER);
        
        Button refreshBtn = new Button("Refresh", VaadinIcon.REFRESH.create());
        refreshBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        refreshBtn.addClickListener(e -> UI.getCurrent().getPage().reload());
        
        Button newBackorderBtn = new Button("New Backorder", VaadinIcon.PLUS.create());
        newBackorderBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        newBackorderBtn.addClickListener(e -> {
            // Navigate to new backorder page
            UI.getCurrent().navigate("backorders/new");
        });
        
        actions.add(refreshBtn, newBackorderBtn);
        
        // Add to header
        header.expand(titleLayout);
        header.add(titleLayout, actions);
        
        return header;
    }
    
    private Component createDashboardContent() {
        VerticalLayout content = new VerticalLayout();
        content.addClassName("dashboard-content");
        content.setPadding(true);
        content.setSpacing(true);
        content.setSizeFull();
        
        // Add metric cards
    //    MetricCards metricCards = new MetricCards(backorderService, partService);
//content.add(metricCards);
        
        // Add charts and recent activity in a row
        HorizontalLayout chartsRow = new HorizontalLayout();
        chartsRow.addClassName("charts-row");
        chartsRow.setWidthFull();
        chartsRow.setSpacing(true);
        chartsRow.setAlignItems(Alignment.STRETCH);
        
        // Charts section (takes 2/3 width)
        Div chartsSection = new Div();
        chartsSection.addClassName("charts-section");
        chartsSection.getStyle()
            .set("flex", "2")
            .set("min-width", "0");
        
        // Add charts component
//InventoryCharts inventoryCharts = new InventoryCharts(partService);
//        chartsSection.add(inventoryCharts);
        
        // Recent activity section (takes 1/3 width)
        Div activitySection = new Div();
        activitySection.addClassName("activity-section");
        activitySection.getStyle()
            .set("flex", "1")
            .set("min-width", "0");
        
        // Add recent activity component
        activitySection.add(createRecentActivity());
        
        chartsRow.add(chartsSection, activitySection);
        chartsRow.expand(chartsSection);
        
        content.add(chartsRow);
        content.setFlexGrow(1, chartsRow);
        
        return content;
    }
    
    private Component createRecentActivity() {
        VerticalLayout layout = new VerticalLayout();
        layout.addClassName("recent-activity");
        layout.setPadding(true);
        layout.setSpacing(false);
        layout.getStyle()
            .set("background", "var(--lumo-base-color)")
            .set("border-radius", "var(--lumo-border-radius-l)")
            .set("box-shadow", "0 1px 2px 0 rgba(0, 0, 0, 0.05)")
            .set("height", "100%");
        
        // Header
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        
        H2 title = new H2("Recent Activity");
        title.getStyle()
            .set("margin", "0")
            .set("font-size", "var(--lumo-font-size-l)");
            
        Button viewAllBtn = new Button("View All", VaadinIcon.ARROW_RIGHT.create());
        viewAllBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        viewAllBtn.getStyle().set("font-size", "var(--lumo-font-size-xs)");
        
        header.add(title, viewAllBtn);
        
        // Activity items (placeholder)
        VerticalLayout activityItems = new VerticalLayout();
        activityItems.setPadding(false);
        activityItems.setSpacing(true);
        
        // Add sample activity items
        activityItems.add(
            createActivityItem("New backorder #BO-2023-0452", "5 min ago", "pending"),
            createActivityItem("Low stock alert: Brake Pads", "1 hour ago", "warning"),
            createActivityItem("Shipment received: Oil Filters (50 units)", "3 hours ago", "success"),
            createActivityItem("New supplier added: Global Auto Parts", "Yesterday", "info")
        );
        
        layout.add(header, activityItems);
        layout.setFlexGrow(1, activityItems);
        
        return layout;
    }
    
    private Component createActivityItem(String text, String time, String type) {
        HorizontalLayout item = new HorizontalLayout();
        item.setSpacing(true);
        item.setAlignItems(Alignment.START);
        item.getStyle()
            .set("padding", "var(--lumo-space-s)")
            .set("border-radius", "var(--lumo-border-radius-m)")
            .set("background", "var(--lumo-contrast-5pct)");
        
        // Status indicator
        Div indicator = new Div();
        indicator.addClassName("activity-indicator " + type);
        indicator.getStyle()
            .set("width", "8px")
            .set("height", "8px")
            .set("border-radius", "50%")
            .set("margin-top", "var(--lumo-space-xs)")
            .set("flex-shrink", "0");
        
        // Content
        VerticalLayout content = new VerticalLayout();
        content.setSpacing(false);
        content.setPadding(false);
        
        Span textSpan = new Span(text);
        textSpan.getStyle()
            .set("font-size", "var(--lumo-font-size-s)")
            .set("line-height", "1.4");
            
        Span timeSpan = new Span(time);
        timeSpan.addClassName("activity-time");
        timeSpan.getStyle()
            .set("font-size", "var(--lumo-font-size-xs)")
            .set("color", "var(--lumo-secondary-text-color)");
            
        content.add(textSpan, timeSpan);
        
        item.add(indicator, content);
        item.expand(content);
        
        return item;
    }
}
