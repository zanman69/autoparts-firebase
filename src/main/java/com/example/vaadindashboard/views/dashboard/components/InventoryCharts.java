package com.example.vaadindashboard.views.dashboard.components;

import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.charts.model.*;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.charts.model.style.SolidColor;

import java.util.List;
import java.util.Arrays;
import java.util.logging.Logger;
import java.util.logging.Level;

public class InventoryCharts extends VerticalLayout {
    
    private static final Logger LOGGER = Logger.getLogger(InventoryCharts.class.getName());
    
    private static final String STOCK_COVER_TAB_ID = "stock-cover";
    private static final String STOCKOUT_TAB_ID = "stockout";
    private static final String EXCESS_TAB_ID = "excess";
    
    private final VerticalLayout chartContainer = new VerticalLayout();
    private final Tabs tabs = new Tabs();
    
    public InventoryCharts() {
        initializeComponent();
        createTabs();
        setupLayout();
        addTabChangeListener();
        
        // Load initial chart
        loadStockCoverChart();
    }
    
    private void initializeComponent() {
        addClassName("inventory-charts");
        setPadding(false);
        setSpacing(false);
        setWidthFull();
        setHeight("600px");
        
        chartContainer.setPadding(false);
        chartContainer.setSpacing(false);
        chartContainer.setWidthFull();
        chartContainer.setFlexGrow(1, chartContainer);
    }
    
    private void createTabs() {
        Tab stockCoverTab = new Tab("Stock Cover");
        stockCoverTab.setId(STOCK_COVER_TAB_ID);
        
        Tab stockoutTab = new Tab("Stockout Frequency");
        stockoutTab.setId(STOCKOUT_TAB_ID);
        
        Tab excessTab = new Tab("Excess Inventory");
        excessTab.setId(EXCESS_TAB_ID);
        
        tabs.add(stockCoverTab, stockoutTab, excessTab);
        tabs.setWidthFull();
    }
    
    private void setupLayout() {
        add(tabs, chartContainer);
        expand(chartContainer);
    }
    
    private void addTabChangeListener() {
        tabs.addSelectedChangeListener(event -> {
            Tab selectedTab = event.getSelectedTab();
            if (selectedTab == null) return;
            
            String tabId = selectedTab.getId().orElse("");
            chartContainer.removeAll();
            
            switch (tabId) {
                case STOCK_COVER_TAB_ID:
                    loadStockCoverChart();
                    break;
                case STOCKOUT_TAB_ID:
                    loadStockoutChart();
                    break;
                case EXCESS_TAB_ID:
                    loadExcessInventoryChart();
                    break;
                default:
                    loadStockCoverChart();
            }
        });
    }
    
    private void loadStockCoverChart() {
        try {
            Chart chart = createStockCoverChart();
            chart.setWidthFull();
            chart.setHeight("400px");
            chartContainer.removeAll();
            chartContainer.add(chart);
        } catch (Exception e) {
            handleChartError("Error loading stock cover chart", e);
        }
    }
    
    private void loadStockoutChart() {
        try {
            Chart chart = createStockoutChart();
            chart.setWidthFull();
            chart.setHeight("400px");
            chartContainer.removeAll();
            chartContainer.add(chart);
        } catch (Exception e) {
            handleChartError("Error loading stockout chart", e);
        }
    }
    
    private void loadExcessInventoryChart() {
        try {
            Chart chart = createExcessInventoryChart();
            chart.setWidthFull();
            chart.setHeight("400px");
            chartContainer.removeAll();
            chartContainer.add(chart);
        } catch (Exception e) {
            handleChartError("Error loading excess inventory chart", e);
        }
    }
    
    private void handleChartError(String message, Exception e) {
        LOGGER.log(Level.SEVERE, message, e);
        
        chartContainer.removeAll();
        chartContainer.add(new Span("Chart could not be loaded. Please try again later."));
    }
    
    private Chart createStockCoverChart() {
        String[] categories = {"Brakes", "Filters", "Belts", "Spark Plugs", "Oil"};
        Number[] currentStock = {45.0, 32.0, 67.0, 28.0, 53.0};
        Number[] targetStock = {30.0, 30.0, 30.0, 30.0, 30.0};
        
        Chart chart = new Chart(ChartType.COLUMN);
        
        Configuration config = chart.getConfiguration();
        config.setTitle("Stock Cover Analysis");
        
        XAxis xAxis = new XAxis();
        xAxis.setCategories(categories);
        xAxis.setTitle(new AxisTitle("Product Category"));
        config.addxAxis(xAxis);
        
        YAxis yAxis = new YAxis();
        yAxis.setMin(0);
        yAxis.setTitle(new AxisTitle("Days of Inventory"));
        config.addyAxis(yAxis);
        
        config.getLegend().setEnabled(true);
        
        Tooltip tooltip = new Tooltip();
        tooltip.setHeaderFormat("<b>{point.x}</b><br/>");
        tooltip.setPointFormat("{series.name}: {point.y} days");
        config.setTooltip(tooltip);
        
        PlotOptionsColumn plotOptions = new PlotOptionsColumn();
        plotOptions.setGrouping(false);
        plotOptions.setBorderWidth(0);
        config.setPlotOptions(plotOptions);
        
        ListSeries currentSeries = new ListSeries("Current Stock Cover", currentStock);
        PlotOptionsColumn currentOptions = new PlotOptionsColumn();
        currentOptions.setColor(new SolidColor("#4CAF50"));
        currentSeries.setPlotOptions(currentOptions);
        
        ListSeries targetSeries = new ListSeries("Target", targetStock);
        PlotOptionsColumn targetOptions = new PlotOptionsColumn();
        targetOptions.setColor(new SolidColor("#FF5722"));
        targetSeries.setPlotOptions(targetOptions);
        
        config.setSeries(currentSeries, targetSeries);
        
        return chart;
    }
    
    private Chart createStockoutChart() {
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", 
                          "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        Number[] stockoutRates = {4.2, 3.8, 3.5, 3.1, 2.9, 3.2, 3.0, 2.7, 2.5, 2.3, 2.1, 1.9};
        Number[] targetRates = {2.5, 2.5, 2.5, 2.5, 2.5, 2.5, 2.5, 2.5, 2.5, 2.5, 2.5, 2.5};
        
        Chart chart = new Chart(ChartType.LINE);
        
        Configuration config = chart.getConfiguration();
        config.setTitle("Stockout Frequency Trend");
        
        XAxis xAxis = new XAxis();
        xAxis.setCategories(months);
        xAxis.setTitle(new AxisTitle("Month"));
        config.addxAxis(xAxis);
        
        YAxis yAxis = new YAxis();
        yAxis.setMin(0);
        yAxis.setMax(5);
        yAxis.setTitle(new AxisTitle("Stockout Rate (%)"));
        config.addyAxis(yAxis);
        
        config.getLegend().setEnabled(true);
        
        Tooltip tooltip = new Tooltip();
        tooltip.setHeaderFormat("<b>{point.x}</b><br/>");
        tooltip.setPointFormat("{series.name}: {point.y}%");
        config.setTooltip(tooltip);
        
        PlotOptionsLine plotOptions = new PlotOptionsLine();
        plotOptions.setMarker(new Marker(false));
        config.setPlotOptions(plotOptions);
        
        ListSeries stockoutSeries = new ListSeries("Stockout Rate", stockoutRates);
        PlotOptionsLine stockoutOptions = new PlotOptionsLine();
        stockoutOptions.setColor(new SolidColor("#2196F3"));
        stockoutSeries.setPlotOptions(stockoutOptions);
        
        ListSeries targetSeries = new ListSeries("Target", targetRates);
        PlotOptionsLine targetOptions = new PlotOptionsLine();
        targetOptions.setColor(new SolidColor("#FF5722"));
        targetOptions.setDashStyle(DashStyle.DASH);
        targetSeries.setPlotOptions(targetOptions);
        
        config.setSeries(stockoutSeries, targetSeries);
        
        return chart;
    }
    
    private Chart createExcessInventoryChart() {
        String[] categories = {"Brakes", "Filters", "Belts", "Spark Plugs", "Oil"};
        Number[] excessValues = {4500.0, 3200.0, 2800.0, 1500.0, 900.0};
        
        Chart chart = new Chart(ChartType.PIE);
        
        Configuration config = chart.getConfiguration();
        config.setTitle("Excess Inventory Distribution");
        
        PlotOptionsPie plotOptions = new PlotOptionsPie();
        plotOptions.setAllowPointSelect(true);
        plotOptions.setCursor(Cursor.POINTER);
        plotOptions.setShowInLegend(true);
        config.setPlotOptions(plotOptions);
        
        Tooltip tooltip = new Tooltip();
        tooltip.setPointFormat("<b>{point.name}</b>: ${point.y:,.0f}");
        config.setTooltip(tooltip);
        
        DataSeries series = new DataSeries("Excess Inventory");
        String[] colors = {"#4CAF50", "#2196F3", "#FF9800", "#9C27B0", "#607D8B"};
        
        for (int i = 0; i < categories.length; i++) {
            DataSeriesItem item = new DataSeriesItem(categories[i], excessValues[i]);
            item.setColor(new SolidColor(colors[i % colors.length]));
            series.add(item);
        }
        
        config.setSeries(series);
        
        Legend legend = config.getLegend();
        legend.setAlign(HorizontalAlign.RIGHT);
        legend.setVerticalAlign(VerticalAlign.MIDDLE);
        legend.setLayout(LayoutDirection.VERTICAL);
        
        return chart;
    }
    
    // Public method to refresh charts with new data
    public void refreshCharts() {
        if (tabs.getSelectedTab() != null) {
            String tabId = tabs.getSelectedTab().getId().orElse("");
            chartContainer.removeAll();
            
            switch (tabId) {
                case STOCK_COVER_TAB_ID:
                    loadStockCoverChart();
                    break;
                case STOCKOUT_TAB_ID:
                    loadStockoutChart();
                    break;
                case EXCESS_TAB_ID:
                    loadExcessInventoryChart();
                    break;
                default:
                    loadStockCoverChart();
            }
        }
    }
    
    // Method to update chart data (you can extend this for real data integration)
    public void updateChartData(String chartType, Object data) {
        // This method can be implemented to update charts with real data
        // For now, it just refreshes the current chart
        refreshCharts();
    }
}