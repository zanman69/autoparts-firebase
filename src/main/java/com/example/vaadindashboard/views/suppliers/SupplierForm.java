package com.example.vaadindashboard.views.suppliers;

import com.example.vaadindashboard.model.Supplier;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.shared.Registration;

public class SupplierForm extends FormLayout {
    private final Binder<Supplier> binder = new BeanValidationBinder<>(Supplier.class);
    
    private final TextField name = new TextField("Name");
    private final EmailField contactEmail = new EmailField("Email");
    private final TextField contactPhone = new TextField("Phone");
    private final TextField website = new TextField("Website");
    
    private final Button save = new Button("Save");
    private final Button delete = new Button("Delete");
    private final Button close = new Button("Cancel");
    
    private Supplier supplier;
    
    public SupplierForm(Supplier supplier) {
        this.supplier = supplier;
        
        addClassName("supplier-form");
        
        // Configure form fields
        name.setRequired(true);
        contactEmail.setRequired(true);
        
        // Configure binder
        binder.bindInstanceFields(this);
        binder.readBean(supplier);
        
        // Add components to layout
        add(name, contactEmail, contactPhone, website, createButtonsLayout());
    }
    
    private HorizontalLayout createButtonsLayout() {
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        
        save.addClickShortcut(Key.ENTER);
        close.addClickShortcut(Key.ESCAPE);
        
        save.addClickListener(event -> validateAndSave());
        delete.addClickListener(event -> fireEvent(new DeleteEvent(this, supplier)));
        close.addClickListener(event -> fireEvent(new CloseEvent(this)));
        
        binder.addStatusChangeListener(e -> save.setEnabled(binder.isValid()));
        
        return new HorizontalLayout(save, delete, close);
    }
    
    private void validateAndSave() {
        try {
            binder.writeBean(supplier);
            fireEvent(new SaveEvent(this, supplier));
        } catch (ValidationException e) {
            e.printStackTrace();
        }
    }
    
    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
        binder.readBean(supplier);
    }
    
    public Supplier getSupplier() {
        return supplier;
    }
    
    // Events
    public static abstract class SupplierFormEvent extends ComponentEvent<SupplierForm> {
        private final Supplier supplier;

        protected SupplierFormEvent(SupplierForm source, Supplier supplier) {
            super(source, false);
            this.supplier = supplier;
        }

        public Supplier getSupplier() {
            return supplier;
        }
    }

    public static class SaveEvent extends SupplierFormEvent {
        SaveEvent(SupplierForm source, Supplier supplier) {
            super(source, supplier);
        }
    }

    public static class DeleteEvent extends SupplierFormEvent {
        DeleteEvent(SupplierForm source, Supplier supplier) {
            super(source, supplier);
        }
    }

    public static class CloseEvent extends SupplierFormEvent {
        CloseEvent(SupplierForm source) {
            super(source, null);
        }
    }

    public <T extends ComponentEvent<?>> Registration addListener(Class<T> eventType,
            ComponentEventListener<T> listener) {
        return getEventBus().addListener(eventType, listener);
    }
    
    // Convenience methods for adding listeners
    public void addSaveListener(ComponentEventListener<SaveEvent> listener) {
        addListener(SaveEvent.class, listener);
    }
    
    public void addDeleteListener(ComponentEventListener<DeleteEvent> listener) {
        addListener(DeleteEvent.class, listener);
    }
    
    public void addCloseListener(ComponentEventListener<CloseEvent> listener) {
        addListener(CloseEvent.class, listener);
    }
}
