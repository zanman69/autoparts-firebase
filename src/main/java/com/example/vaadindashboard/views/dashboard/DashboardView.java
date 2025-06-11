package com.example.vaadindashboard.views.dashboard;

import com.example.vaadindashboard.views.MainLayout;
import com.example.vaadindashboard.views.dashboard.components.InventoryCharts;
import com.example.vaadindashboard.views.dashboard.components.MetricCards;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@PageTitle("Dashboard | Auto Parts Management")
@Route(value = "dashboard", layout = MainLayout.class)
@RouteAlias(value = "", layout = MainLayout.class)
@AnonymousAllowed
public class DashboardView extends VerticalLayout {
    
    public DashboardView() {
        addClassName("dashboard-view");
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        
        add(createHeader(), createDashboardContent());
    }
    
    private Component createHeader() {
        VerticalLayout header = new VerticalLayout();
        header.addClassName("dashboard-header");
        header.setPadding(true);
        header.setSpacing(false);
        
        H1 title = new H1("Dashboard");
        title.addClassName("dashboard-title");
        header.add(title);
        
        // Add date range picker and other header controls here
        
        return header;
    }
    
    private Component createDashboardContent() {
        VerticalLayout content = new VerticalLayout();
        content.addClassName("dashboard-content");
        content.setPadding(true);
        content.setSpacing(true);
        content.setSizeFull();
        
        // Add metric cards
        MetricCards metricCards = new MetricCards();
        content.add(metricCards);
        
        // Add charts
        content.add(new InventoryCharts());
        
        return content;
    }
}
