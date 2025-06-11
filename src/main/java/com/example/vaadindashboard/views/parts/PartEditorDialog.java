package com.example.vaadindashboard.views.parts;

import com.example.vaadindashboard.model.Part;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.shared.Registration;

public class PartEditorDialog extends Dialog {
    
    private final PartForm form;
    private Part part;
    boolean isNew;
    
    public PartEditorDialog(Part part, boolean isNew) {
        this.part = part;
        this.isNew = isNew;
        
        setHeaderTitle((isNew ? "Add New" : "Edit") + " Part");
        
        form = new PartForm();
        form.setPart(part);
        
        // Set dialog properties
        setModal(true);
        setResizable(true);
        setWidth("600px");
        
        // Add form to dialog
        VerticalLayout dialogLayout = new VerticalLayout(form);
        dialogLayout.setPadding(false);
        dialogLayout.setSpacing(false);
        dialogLayout.setWidthFull();
        
        add(dialogLayout);
        
        // Configure save and cancel buttons
        Button saveButton = new Button("Save", e -> validateAndSave());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        Button cancelButton = new Button("Cancel", e -> close());
        
        getHeader().add(cancelButton, saveButton);
        
        // Close on outside click
        setCloseOnOutsideClick(false);
    }
    
    private void validateAndSave() {
        try {
            form.binder.writeBean(part);
            fireEvent(new SaveEvent(this, part));
            close();
        } catch (Exception e) {
            // Validation errors will be shown in the form
        }
    }
    
    public Registration addSaveListener(ComponentEventListener<SaveEvent> listener) {
        return addListener(SaveEvent.class, listener);
    }
    
    public Registration addDeleteListener(ComponentEventListener<DeleteEvent> listener) {
        return addListener(DeleteEvent.class, listener);
    }
    
    public void setPart(Part part) {
        this.part = part;
        form.setPart(part);
    }
    
    public static class SaveEvent extends ComponentEvent<PartEditorDialog> {
        private final Part part;
        
        SaveEvent(PartEditorDialog source, Part part) {
            super(source, false);
            this.part = part;
        }
        
        public Part getPart() {
            return part;
        }
    }
    
    public static class DeleteEvent extends ComponentEvent<PartEditorDialog> {
        private final Part part;
        
        DeleteEvent(PartEditorDialog source, Part part) {
            super(source, false);
            this.part = part;
        }
        
        public Part getPart() {
            return part;
        }
    }
    
    // Helper method to add listeners
    @Override
    public <T extends ComponentEvent<?>> Registration addListener(
            Class<T> eventType, ComponentEventListener<T> listener) {
        return getEventBus().addListener(eventType, listener);
    }
}
