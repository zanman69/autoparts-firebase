package com.example.vaadindashboard.views.dashboard.components;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

public class MetricCards extends HorizontalLayout {
    
    public MetricCards() {
        addClassName("metric-cards");
        setWidthFull();
        setSpacing(true);
        
        add(
            createMetricCard("Stock Cover", "45 days", "+2.5% from last month"),
            createMetricCard("Stockout Frequency", "3.2%", "-0.8% from last month"),
            createMetricCard("Excess Inventory", "R12,450", "5.2% of total")
        );
    }
    
    private Component createMetricCard(String title, String value, String description) {
        Div card = new Div();
        card.addClassName("metric-card");
        
        Div titleDiv = new Div();
        titleDiv.setText(title);
        titleDiv.addClassName("metric-card-title");
        
        Div valueDiv = new Div();
        valueDiv.setText(value);
        valueDiv.addClassName("metric-card-value");
        
        Div descDiv = new Div();
        descDiv.setText(description);
        descDiv.addClassName("metric-card-desc");
        
        card.add(titleDiv, valueDiv, descDiv);
        card.getStyle()
            .set("padding", "1em")
            .set("background", "white")
            .set("border-radius", "8px")
            .set("box-shadow", "0 2px 4px rgba(0,0,0,0.1)")
            .set("flex", "1 1 0");
            
        return card;
    }
}
