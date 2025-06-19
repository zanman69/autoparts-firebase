package com.example.vaadindashboard.views.dashboard;

import com.example.vaadindashboard.service.BackorderService;
import com.example.vaadindashboard.service.PartService;
import com.example.vaadindashboard.views.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.springframework.beans.factory.annotation.Autowired;

@PageTitle("Dashboard | Auto Parts Management")
@Route(value = "dashboard", layout = MainLayout.class)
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
        header.setSpacing(true);
        header.setAlignItems(Alignment.CENTER);
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        
        // Left side - Title and breadcrumb
        VerticalLayout titleLayout = new VerticalLayout();
        titleLayout.setPadding(false);
        titleLayout.setSpacing(false);
        
        // Breadcrumb
        HorizontalLayout breadcrumb = new HorizontalLayout();
        breadcrumb.setSpacing(true);
        breadcrumb.setAlignItems(Alignment.CENTER);
        breadcrumb.add(
            new Span("Home"),
            new Icon(VaadinIcon.CHEVRON_RIGHT),
            new Span("Dashboard")
        );
        breadcrumb.getStyle().set("font-size", "var(--lumo-font-size-s)")
            .set("color", "var(--lumo-secondary-text-color)");
        
        // Main title
        H2 title = new H2("Dashboard");
        title.getStyle().set("margin", "0");
        
        titleLayout.add(breadcrumb, title);
        
        // Right side - Actions
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);
        actions.setAlignItems(Alignment.CENTER);
        
        // Add refresh button
        Button refreshBtn = new Button("Refresh", new Icon(VaadinIcon.REFRESH));
        refreshBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        refreshBtn.addClickListener(e -> UI.getCurrent().getPage().reload());
        
        actions.add(refreshBtn);
        
        header.add(titleLayout, actions);
        return header;
    }
    
    private Component createDashboardContent() {
        VerticalLayout content = new VerticalLayout();
        content.addClassName("dashboard-content");
        content.setSizeFull();
        content.setPadding(true);
        content.setSpacing(true);
        
        // Add stats cards
        content.add(createStatsCards());
        
        // Add main content area
        HorizontalLayout mainContent = new HorizontalLayout();
        mainContent.addClassName("main-content");
        mainContent.setSizeFull();
        mainContent.setSpacing(true);
        
        // Left side - Placeholder for recent orders
        VerticalLayout recentOrders = new VerticalLayout();
        recentOrders.addClassName("recent-orders");
        recentOrders.setPadding(true);
        recentOrders.setSpacing(true);
        recentOrders.getStyle()
            .set("background", "var(--lumo-base-color)")
            .set("border-radius", "var(--lumo-border-radius-m)")
            .set("box-shadow", "var(--lumo-box-shadow-s)")
            .set("flex", "2");
        
        H3 ordersTitle = new H3("Recent Orders");
        ordersTitle.getStyle().set("margin", "0 0 1rem 0");
        recentOrders.add(ordersTitle);
        
        // Right side - Recent activity
        VerticalLayout recentActivity = new VerticalLayout();
        recentActivity.addClassName("recent-activity");
        recentActivity.setPadding(true);
        recentActivity.setSpacing(true);
        recentActivity.getStyle()
            .set("background", "var(--lumo-base-color)")
            .set("border-radius", "var(--lumo-border-radius-m)")
            .set("box-shadow", "var(--lumo-box-shadow-s)")
            .set("flex", "1");
        
        H3 activityTitle = new H3("Recent Activity");
        activityTitle.getStyle().set("margin", "0 0 1rem 0");
        recentActivity.add(activityTitle);
        
        mainContent.add(recentOrders, recentActivity);
        content.add(mainContent);
        content.setFlexGrow(1, mainContent);
        
        return content;
    }
    
    private Component createStatsCards() {
        HorizontalLayout statsLayout = new HorizontalLayout();
        statsLayout.addClassName("stats-cards");
        statsLayout.setWidthFull();
        statsLayout.setSpacing(true);
        
        // Stat Card 1: Total Orders
        statsLayout.add(createStatCard(
            "Total Orders", 
            "1,287", 
            "+12.5% from last month", 
            VaadinIcon.CART, 
            "var(--lumo-primary-color)",
            "#e3f2fd"
        ));
        
        // Stat Card 2: Revenue
        statsLayout.add(createStatCard(
            "Revenue", 
            "$28,745", 
            "+8.2% from last month", 
            VaadinIcon.MONEY, 
            "var(--lumo-success-color)",
            "#e8f5e9"
        ));
        
        // Stat Card 3: Pending Orders
        statsLayout.add(createStatCard(
            "Pending Orders", 
            "56", 
            "3 new today", 
            VaadinIcon.CLOCK, 
            "var(--lumo-warning-color)",
            "#fff8e1"
        ));
        
        // Stat Card 4: Low Stock Items
        statsLayout.add(createStatCard(
            "Low Stock", 
            "24", 
            "5 need reorder", 
            VaadinIcon.WARNING, 
            "var(--lumo-error-color)",
            "#ffebee"
        ));
        
        return statsLayout;
    }
    
    private Component createStatCard(String title, String value, String description, 
                                   VaadinIcon icon, String iconColor, String iconBg) {
        VerticalLayout card = new VerticalLayout();
        card.addClassName("stat-card");
        card.setPadding(true);
        card.setSpacing(true);
        card.getStyle()
            .set("background", "var(--lumo-base-color)")
            .set("border-radius", "var(--lumo-border-radius-m)")
            .set("box-shadow", "var(--lumo-box-shadow-s)")
            .set("flex", "1")
            .set("min-width", "200px");
        
        // Icon with background
        Div iconContainer = new Div();
        iconContainer.addClassName("stat-icon");
        iconContainer.getStyle()
            .set("display", "flex")
            .set("align-items", "center")
            .set("justify-content", "center")
            .set("width", "48px")
            .set("height", "48px")
            .set("border-radius", "50%")
            .set("background", iconBg);
        
        Icon statIcon = icon.create();
        statIcon.setSize("24px");
        statIcon.setColor(iconColor);
        iconContainer.add(statIcon);
        
        // Title
        Span titleSpan = new Span(title);
        titleSpan.getStyle()
            .set("font-size", "var(--lumo-font-size-s)")
            .set("color", "var(--lumo-secondary-text-color)")
            .set("margin", "0");
        
        // Value
        H3 valueSpan = new H3(value);
        valueSpan.getStyle()
            .set("font-size", "var(--lumo-font-size-xxl)")
            .set("font-weight", "600")
            .set("margin", "4px 0 0 0");
        
        // Description
        Span descSpan = new Span(description);
        descSpan.getStyle()
            .set("font-size", "var(--lumo-font-size-xs)")
            .set("color", "var(--lumo-tertiary-text-color)");
        
        card.add(iconContainer, titleSpan, valueSpan, descSpan);
        card.setFlexGrow(1, valueSpan);
        
        return card;
    }
}
