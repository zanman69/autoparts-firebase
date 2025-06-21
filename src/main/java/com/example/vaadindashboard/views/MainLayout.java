package com.example.vaadindashboard.views;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.theme.lumo.LumoUtility;

public class MainLayout extends AppLayout {
    
    public MainLayout() {
        // Create the header
        Image logo = new Image("icons/icon.png", "Auto Parts Logo");
        logo.setHeight("40px");
        
        H1 title = new H1("Auto Parts Management");
        title.getStyle()
            .set("font-size", "var(--lumo-font-size-l)")
            .set("margin", "0 0 0 var(--lumo-space-m)");
        
        // Header with logo and title
        HorizontalLayout header = new HorizontalLayout(
            new DrawerToggle(),
            logo,
            title
        );
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.setWidthFull();
        header.addClassNames("header", LumoUtility.Padding.Horizontal.MEDIUM);
        
        // Create navigation items
        SideNav nav = createSideNav();
        
        // Add components to the layout
        addToNavbar(true, header);
        addToDrawer(nav);
        
        // Configure the drawer
        setPrimarySection(Section.DRAWER);
        setDrawerOpened(false);
    }
    
    private SideNav createSideNav() {
        SideNav nav = new SideNav();
        nav.setLabel("Main Menu");
        
        // Dashboard
        nav.addItem(new SideNavItem("Dashboard", "dashboard", VaadinIcon.DASHBOARD.create()));
        
        // Parts Management
        SideNavItem partsSection = new SideNavItem("Parts");
        partsSection.setPrefixComponent(VaadinIcon.PACKAGE.create());
        partsSection.addItem(new SideNavItem("Search Parts", "parts/search"));
        partsSection.addItem(new SideNavItem("All Parts", "parts"));
        partsSection.addItem(new SideNavItem("Manage Supersessions", "parts/supersessions"));
        nav.addItem(partsSection);
        
        // Suppliers Management
        SideNavItem suppliersSection = new SideNavItem("Suppliers");
        suppliersSection.setPrefixComponent(VaadinIcon.STOCK.create());
        suppliersSection.addItem(new SideNavItem("All Suppliers", "suppliers"));
        suppliersSection.addItem(new SideNavItem("Supplier Parts", "supplier-parts"));
        nav.addItem(suppliersSection);
        
        // Backorders
        nav.addItem(new SideNavItem("Backorders", "backorders", VaadinIcon.CART.create()));
        
        // Customers
        nav.addItem(new SideNavItem("Customers", "customers", VaadinIcon.USERS.create()));
        
        // Tickets
        nav.addItem(new SideNavItem("Tickets", "tickets", VaadinIcon.TICKET.create()));
        
        // Sage Integration
        nav.addItem(new SideNavItem("Sage Sync", "sage-sync", VaadinIcon.CLOUD_O.create()));
        
        // Reports
        nav.addItem(new SideNavItem("Reports", "reports", VaadinIcon.CHART.create()));
        
        return nav;
    }
}
