package com.example.vaadindashboard.views;

import com.example.vaadindashboard.components.TicketForm;
import com.example.vaadindashboard.model.Ticket;
import com.example.vaadindashboard.service.TicketService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@PageTitle("Tickets | Dashboard")
@Route(value = "tickets", layout = MainLayout.class)
public class TicketsView extends VerticalLayout {
    
    private final TicketService ticketService;
    private final Grid<Ticket> grid = new Grid<>(Ticket.class, false);
    private final TextField filterText = new TextField();
    private TicketForm form;

    public TicketsView(TicketService ticketService) {
        this.ticketService = ticketService;
        addClassName("tickets-view");
        setSizeFull();
        
        configureGrid();
        configureForm();
        
        add(
            getToolbar(),
            getContent()
        );
        
        updateList();
        closeEditor();
    }
    
    private void configureGrid() {
        grid.addClassName("ticket-grid");
        grid.setSizeFull();
        
        // Configure columns
        grid.addColumn(Ticket::getTitle).setHeader("Title").setSortable(true);
        grid.addColumn(ticket -> ticket.getStatus().name()).setHeader("Status").setSortable(true);
        grid.addColumn(ticket -> ticket.getPriority().name()).setHeader("Priority").setSortable(true);
        grid.addColumn(Ticket::getCreatedDate).setHeader("Created").setSortable(true);
        
        // Configure selection
        grid.asSingleSelect().addValueChangeListener(event -> 
            editTicket(event.getValue())
        );
    }
    
    private void configureForm() {
        this.form = new TicketForm();
        this.form.setWidth("25em");
        
        this.form.addListener(TicketForm.SaveEvent.class, this::saveTicket);
        this.form.addListener(TicketForm.DeleteEvent.class, this::deleteTicket);
        this.form.addListener(TicketForm.CloseEvent.class, e -> closeEditor());
    }
    
    private HorizontalLayout getToolbar() {
        filterText.setPlaceholder("Filter by title...");
        filterText.setClearButtonVisible(true);
        filterText.setValueChangeMode(ValueChangeMode.LAZY);
        filterText.addValueChangeListener(e -> updateList());
        
        Button addTicketButton = new Button("Add ticket");
        addTicketButton.addClickListener(click -> addTicket());
        
        HorizontalLayout toolbar = new HorizontalLayout(filterText, addTicketButton);
        toolbar.addClassName("toolbar");
        return toolbar;
    }
    
    private HorizontalLayout getContent() {
        HorizontalLayout content = new HorizontalLayout(grid, form);
        content.setFlexGrow(2, grid);
        content.setFlexGrow(1, form);
        content.addClassName("content");
        content.setSizeFull();
        return content;
    }
    
    private void updateList() {
        grid.setItems(ticketService.findAll());
    }
    
    private void addTicket() {
        grid.asSingleSelect().clear();
        editTicket(new Ticket());
    }
    
    private void editTicket(Ticket ticket) {
        if (ticket == null) {
            closeEditor();
        } else {
            form.setTicket(ticket);
            form.setVisible(true);
            addClassName("editing");
        }
    }
    
    private void closeEditor() {
        form.setTicket(null);
        form.setVisible(false);
        removeClassName("editing");
    }
    
    private void saveTicket(TicketForm.SaveEvent event) {
        ticketService.save(event.getTicket());
        updateList();
        closeEditor();
    }
    
    private void deleteTicket(TicketForm.DeleteEvent event) {
        ticketService.delete(event.getTicket());
        updateList();
        closeEditor();
    }
}
