package com.example.vaadindashboard.components;

import com.example.vaadindashboard.model.Ticket;
import com.example.vaadindashboard.model.TicketPriority;
import com.example.vaadindashboard.model.TicketStatus;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.shared.Registration;

public class TicketForm extends FormLayout {
    private final Binder<Ticket> binder = new BeanValidationBinder<>(Ticket.class);
    
    private Ticket ticket;
    
    // Form fields
    private final TextField title = new TextField("Title");
    private final TextArea description = new TextArea("Description");
    private final ComboBox<TicketStatus> status = new ComboBox<>("Status");
    private final ComboBox<TicketPriority> priority = new ComboBox<>("Priority");
    
    // Buttons
    private final Button save = new Button("Save");
    private final Button delete = new Button("Delete");
    private final Button close = new Button("Cancel");
    
    public TicketForm() {
        addClassName("ticket-form");
        
        // Configure form fields
        configureFields();
        
        // Add components to layout
        add(title, description, status, priority, createButtonsLayout());
        
        // Configure binder
        binder.bindInstanceFields(this);
    }
    
    private void configureFields() {
        status.setItems(TicketStatus.values());
        priority.setItems(TicketPriority.values());
        
        // Set default values
        status.setValue(TicketStatus.OPEN);
        priority.setValue(TicketPriority.MEDIUM);
        
        // Field configurations
        title.setRequired(true);
        title.setClearButtonVisible(true);
        description.setClearButtonVisible(true);
        description.setHeight("150px");
    }
    
    private HorizontalLayout createButtonsLayout() {
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        
        // Button click handlers
        save.addClickListener(event -> validateAndSave());
        delete.addClickListener(event -> fireEvent(new DeleteEvent(this, ticket)));
        close.addClickListener(event -> fireEvent(new CloseEvent(this)));
        
        // Enable/disable save button based on form validity
        binder.addStatusChangeListener(e -> save.setEnabled(binder.isValid()));
        
        return new HorizontalLayout(save, delete, close);
    }
    
    private void validateAndSave() {
        try {
            binder.writeBean(ticket);
            fireEvent(new SaveEvent(this, ticket));
        } catch (ValidationException e) {
            e.printStackTrace();
        }
    }
    
    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
        binder.readBean(ticket);
    }
    
    // Events
    public static abstract class TicketFormEvent extends ComponentEvent<TicketForm> {
        private final Ticket ticket;
        
        protected TicketFormEvent(TicketForm source, Ticket ticket) {
            super(source, false);
            this.ticket = ticket;
        }
        
        public Ticket getTicket() {
            return ticket;
        }
    }
    
    public static class SaveEvent extends TicketFormEvent {
        SaveEvent(TicketForm source, Ticket ticket) {
            super(source, ticket);
        }
    }
    
    public static class DeleteEvent extends TicketFormEvent {
        DeleteEvent(TicketForm source, Ticket ticket) {
            super(source, ticket);
        }
    }
    
    public static class CloseEvent extends TicketFormEvent {
        CloseEvent(TicketForm source) {
            super(source, null);
        }
    }
    
    public <T extends ComponentEvent<?>> Registration addListener(Class<T> eventType,
                                                                  ComponentEventListener<T> listener) {
        return getEventBus().addListener(eventType, listener);
    }
}
