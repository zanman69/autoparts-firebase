package com.example.vaadindashboard.views.parts;

import com.example.vaadindashboard.model.Part;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.shared.Registration;
import lombok.Getter;

import java.math.BigDecimal;

public class PartForm extends FormLayout {
    private Part part;
    
    // Form fields
    private final TextField partNumber = new TextField("Part Number");
    private final TextField name = new TextField("Name");
    private final TextArea description = new TextArea("Description");
    private final NumberField price = new NumberField("Price");
    private final NumberField quantityInStock = new NumberField("Quantity in Stock");
    
    // Buttons
    private final Button save = new Button("Save");
    private final Button delete = new Button("Delete");
    private final Button close = new Button("Cancel");
    
    // Binder for form validation
    @Getter
    final Binder<Part> binder = new BeanValidationBinder<>(Part.class);
    
    public PartForm() {
        addClassName("part-form");
        
        // Configure form fields
        partNumber.setRequired(true);
        name.setRequired(true);
        price.setSuffixComponent(new com.vaadin.flow.component.html.Span("$"));
        price.setMin(0.0);
        price.setStep(0.01);
        quantityInStock.setMin(0);
        quantityInStock.setStep(1);
        
        // Configure binder with proper BigDecimal converter
        binder.forField(price)
                .withConverter(
                        value -> value != null ? BigDecimal.valueOf(value) : null,
                        value -> value != null ? value.doubleValue() : null,
                        "Please enter a valid price"
                )
                .bind(Part::getPrice, Part::setPrice);
        
        // Bind other fields
        binder.forField(partNumber).bind(Part::getPartNumber, Part::setPartNumber);
        binder.forField(name).bind(Part::getName, Part::setName);
        binder.forField(description).bind(Part::getDescription, Part::setDescription);
        binder.forField(quantityInStock)
                .withConverter(
                        value -> value != null ? value.intValue() : null,
                        value -> value != null ? value.doubleValue() : null,
                        "Please enter a valid quantity"
                )
                .bind(Part::getQuantityInStock, Part::setQuantityInStock);
        
        // Add fields to form
        add(
            partNumber,
            name,
            description,
            price,
            quantityInStock,
            createButtonsLayout()
        );
    }
    
    private HorizontalLayout createButtonsLayout() {
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        
        save.addClickShortcut(Key.ENTER);
        close.addClickShortcut(Key.ESCAPE);
        
        // Add click listeners
        save.addClickListener(event -> validateAndSave());
        delete.addClickListener(event -> fireEvent(new DeleteEvent(this, part)));
        close.addClickListener(event -> fireEvent(new CloseEvent(this)));
        
        binder.addStatusChangeListener(e -> save.setEnabled(binder.isValid()));
        
        return new HorizontalLayout(save, delete, close);
    }
    
    private void validateAndSave() {
        try {
            binder.writeBean(part);
            fireEvent(new SaveEvent(this, part));
        } catch (ValidationException e) {
            e.printStackTrace();
        }
    }
    
    public void setPart(Part part) {
        this.part = part;
        binder.readBean(part);
    }
    
    // Events
    public static abstract class PartFormEvent extends ComponentEvent<PartForm> {
        private final Part part;
        
        protected PartFormEvent(PartForm source, Part part) {
            super(source, false);
            this.part = part;
        }
        
        public Part getPart() {
            return part;
        }
    }
    
    public static class SaveEvent extends PartFormEvent {
        SaveEvent(PartForm source, Part part) {
            super(source, part);
        }
    }
    
    public static class DeleteEvent extends PartFormEvent {
        DeleteEvent(PartForm source, Part part) {
            super(source, part);
        }
    }
    
    public static class CloseEvent extends PartFormEvent {
        CloseEvent(PartForm source) {
            super(source, null);
        }
    }
    
    public <T extends ComponentEvent<?>> Registration addListener(Class<T> eventType,
            ComponentEventListener<T> listener) {
        return getEventBus().addListener(eventType, listener);
    }
}