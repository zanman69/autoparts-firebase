package com.example.vaadindashboard.views;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;

@PageTitle("Tickets | Dashboard")
@Route(value = "tickets", layout = MainLayout.class)
public class TicketsView extends Div {
    
    public TicketsView() {
        add(new H1("Tickets"));
        add(new Div("Tickets dashboard content will go here"));
        setSizeFull();
    }
}
