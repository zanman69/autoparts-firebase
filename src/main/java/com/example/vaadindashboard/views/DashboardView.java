package com.example.vaadindashboard.views;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;

@PageTitle("Dashboard | Home")
@Route(value = "", layout = MainLayout.class)
public class DashboardView extends Div {
    
    public DashboardView() {
        add(new H1("Welcome to Dashboard"));
        add(new Div("Main dashboard content will go here"));
        setSizeFull();
    }
}
