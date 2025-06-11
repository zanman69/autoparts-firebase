package com.example.vaadindashboard.views;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.RouterLink;

public class MainLayout extends AppLayout {
    
    public MainLayout() {
        // Create the header
        H1 title = new H1("Dashboard");
        title.getStyle().set("font-size", "var(--lumo-font-size-l)")
            .set("margin", "0");
            
        // Create the navigation tabs
        Tabs tabs = new Tabs();
        Tab dashboardTab = createTab("Dashboard");
        Tab backordersTab = createTab("Backorders");
        Tab ticketsTab = createTab("Tickets");
        
        tabs.add(dashboardTab, backordersTab, ticketsTab);
        tabs.setOrientation(Tabs.Orientation.HORIZONTAL);
        
        // Set the default selected tab
        tabs.setSelectedTab(dashboardTab);
        
        // Update the URL when a tab is selected
        tabs.addSelectedChangeListener(event -> {
            Tab selectedTab = event.getSelectedTab();
            if (selectedTab != null) {
                RouterLink link = (RouterLink) selectedTab.getChildren().findFirst().orElse(null);
                if (link != null && link.getHref() != null) {
                    getUI().ifPresent(ui -> ui.navigate(link.getHref()));
                }
            }
        });
        
        // Add components to the header
        addToNavbar(new DrawerToggle(), title, tabs);
        
        // Set the drawer to be always visible (like a sidebar)
        setDrawerOpened(false);
    }
    
    private Tab createTab(String viewName) {
        RouterLink link = new RouterLink();
        link.add(viewName);
        
        // Set the route based on the view name
        switch (viewName) {
            case "Dashboard":
                link.setRoute(DashboardView.class);
                break;
            case "Backorders":
                link.setRoute(BackordersView.class);
                break;
            case "Tickets":
                link.setRoute(TicketsView.class);
                break;
        }
        
        link.setTabIndex(-1);
        return new Tab(link);
    }
}
