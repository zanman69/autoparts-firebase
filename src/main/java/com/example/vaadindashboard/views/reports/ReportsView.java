package com.example.vaadindashboard.views.reports;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.LocalDate;

import com.example.vaadindashboard.views.MainLayout;

@PageTitle("Reports | Auto Parts")
@Route(value = "reports", layout = MainLayout.class)
public class ReportsView extends VerticalLayout {

    private final ComboBox<String> reportType = new ComboBox<>("Report Type");
    private final DatePicker startDate = new DatePicker("Start Date");
    private final DatePicker endDate = new DatePicker("End Date");

    public ReportsView() {
        addClassName("reports-view");
        setSizeFull();

        configureFilters();
        add(
            new H2("Reports"),
            createFilters(),
            createCharts()
        );
    }

    private void configureFilters() {
        reportType.setItems(
            "Sales Overview",
            "Inventory Status",
            "Supplier Performance",
            "Backorder Analysis"
        );
        reportType.setValue("Sales Overview");
        reportType.addValueChangeListener(e -> updateCharts());

        endDate.setValue(LocalDate.now());
        startDate.setValue(LocalDate.now().minusMonths(1));
        
        startDate.addValueChangeListener(e -> {
            if (e.getValue() != null && endDate.getValue() != null 
                    && e.getValue().isAfter(endDate.getValue())) {
                endDate.setValue(e.getValue().plusMonths(1));
            }
            updateCharts();
        });
        
        endDate.addValueChangeListener(e -> {
            if (e.getValue() != null && startDate.getValue() != null 
                    && e.getValue().isBefore(startDate.getValue())) {
                startDate.setValue(e.getValue().minusMonths(1));
            }
            updateCharts();
        });
    }

    private Component createFilters() {
        HorizontalLayout filters = new HorizontalLayout(reportType, startDate, endDate);
        filters.setAlignItems(Alignment.BASELINE);
        filters.setPadding(true);
        filters.addClassName("filters");
        return filters;
    }

    private Component createCharts() {
        HorizontalLayout charts = new HorizontalLayout(createSalesChart(), createInventoryChart());
        charts.setSizeFull();
        charts.setFlexGrow(1, charts.getChildren().findFirst().orElseThrow());
        return charts;
    }

    private Component createSalesChart() {
        Div chartContainer = new Div();
        chartContainer.setWidth("100%");
        chartContainer.setHeight("400px");
        chartContainer.getStyle().set("background", "#ffffff");
        chartContainer.getStyle().set("border", "1px solid #e0e0e0");
        chartContainer.getStyle().set("border-radius", "4px");
        chartContainer.getStyle().set("padding", "16px");
        
        // Simple placeholder content
        Div title = new Div();
        title.setText("Sales Overview");
        title.getStyle().set("font-size", "1.2em").set("font-weight", "bold");
        
        Div content = new Div();
        content.setText("Monthly sales data will be displayed here. " +
                      "You can integrate a free charting library like ApexCharts or Chart.js");
        content.getStyle().set("margin-top", "1em");
        
        chartContainer.add(title, content);
        return chartContainer;
    }

    private Component createInventoryChart() {
        Div chartContainer = new Div();
        chartContainer.setWidth("100%");
        chartContainer.setHeight("400px");
        chartContainer.getStyle().set("background", "#ffffff");
        chartContainer.getStyle().set("border", "1px solid #e0e0e0");
        chartContainer.getStyle().set("border-radius", "4px");
        chartContainer.getStyle().set("padding", "16px");
        
        // Simple placeholder content
        Div title = new Div();
        title.setText("Inventory Status");
        title.getStyle().set("font-size", "1.2em").set("font-weight", "bold");
        
        Div content = new Div();
        content.setText("Inventory data will be displayed here. " +
                      "You can integrate a free charting library like ApexCharts or Chart.js");
        content.getStyle().set("margin-top", "1em");
        
        chartContainer.add(title, content);
        return chartContainer;
    }

    private void updateCharts() {
        // This will be called when filters change
        // In a real implementation, you would update the charts here based on the selected filters
    }
}
