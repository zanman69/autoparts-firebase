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
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.shared.Registration;
import lombok.Getter;

import java.math.BigDecimal;

import java.util.function.Function;
import java.util.function.BiConsumer;

public class PartForm extends FormLayout {
    private Part part;
    
    // Basic Info
    private final TextField partNumber = new TextField("Part Number");
    private final TextField name = new TextField("Name");
    private final TextArea description = new TextArea("Description");
    private final TextField category = new TextField("Category");

    // Pricing & Inventory
    private final NumberField price = new NumberField("Price");
    private final NumberField quantityInStock = new NumberField("Quantity in Stock");
    private final NumberField costPrice = new NumberField("Cost Price");
    private final NumberField quantityPerUnit = new NumberField("Quantity / Unit");
    private final NumberField reorderLevel = new NumberField("Reorder Level");
    private final NumberField quantityInDemand = new NumberField("Quantity in Demand");
    private final Checkbox usd = new Checkbox("USD Pricing");

    // Cross-reference Numbers & Costs
    private final TextField masterPartsNumber = new TextField("Master Parts PN");
    private final NumberField masterPartsCost = new NumberField("Master Parts Cost");
    private final TextField mpdNumber = new TextField("MPD PN");
    private final NumberField mpdCost = new NumberField("MPD Cost");
    private final TextField doverNumber = new TextField("Dover PN");
    private final NumberField doverCost = new NumberField("Dover Cost");

    // Product Information
    private final TextField manufacturer = new TextField("Manufacturer");
    private final TextField vendor = new TextField("Vendor");
    private final TextField vendorPartNumber = new TextField("Vendor Part No");
    private final TextField manufacturerPartNumber = new TextField("Mfr Part No");
    private final TextField serialNumber = new TextField("Serial No");
    private final TextField vehicleModel = new TextField("Vehicle Model");
    private final TextField brakeDiscSpec = new TextField("Brake Disc Spec");
    private final Checkbox active = new Checkbox("Active");
    private final Checkbox divisible = new Checkbox("Divisible");

    // Dates
    private final DatePicker supportStartDate = new DatePicker("Support Start");
    private final DatePicker supportEndDate = new DatePicker("Support End");
    private final DatePicker salesEndDate = new DatePicker("Sales End");

    // Misc
    private final TextField usageUnit = new TextField("Usage Unit");
    private final TextField handler = new TextField("Handler");
    private final NumberField weight = new NumberField("Weight");
    private final NumberField commissionRate = new NumberField("Commission Rate %");
    private final TextField website = new TextField("Website");
    private final TextField productSheetUrl = new TextField("Product Sheet URL");
    private final TextField glAccount = new TextField("GL Account");
    private final TextField createdBy = new TextField("Created By");
    private final TextField relation = new TextField("Relation");
    private final TextField dimensions = new TextField("Dimensions");
    private final TextField taxClass = new TextField("Tax Class");
    private final TextField imageUrl = new TextField("Image URL");
    
    // Buttons
    private final Button save = new Button("Save");
    private final Button delete = new Button("Delete");
    private final Button close = new Button("Cancel");
    
    // Binder for form validation
    @Getter
    final Binder<Part> binder = new BeanValidationBinder<>(Part.class);
    
    public PartForm() {
        setResponsiveSteps(new ResponsiveStep("0", 2));
        addClassName("part-form");
        
        // Configure form fields
        partNumber.setRequired(true);
        name.setRequired(true);
        price.setSuffixComponent(new com.vaadin.flow.component.html.Span("$"));
        price.setMin(0.0);
        price.setStep(0.01);
        quantityInStock.setMin(0);
        quantityInStock.setStep(1);
        
        // Automatic binding disabled due to type mismatches with numeric fields
        // binder.bindInstanceFields(this);

        // Manual bindings for simple (non-numeric) fields
        binder.bind(partNumber, Part::getPartNumber, Part::setPartNumber);
        binder.bind(name, Part::getName, Part::setName);
        binder.bind(description, Part::getDescription, Part::setDescription);
        binder.bind(category, Part::getCategory, Part::setCategory);
        binder.bind(manufacturer, Part::getManufacturer, Part::setManufacturer);
        binder.bind(vendor, Part::getVendor, Part::setVendor);
        binder.bind(vendorPartNumber, Part::getVendorPartNumber, Part::setVendorPartNumber);
        binder.bind(manufacturerPartNumber, Part::getManufacturerPartNumber, Part::setManufacturerPartNumber);
        binder.bind(serialNumber, Part::getSerialNumber, Part::setSerialNumber);
        binder.bind(masterPartsNumber, Part::getMasterPartsNumber, Part::setMasterPartsNumber);
        binder.bind(mpdNumber, Part::getMpdNumber, Part::setMpdNumber);
        binder.bind(doverNumber, Part::getDoverNumber, Part::setDoverNumber);
        binder.bind(website, Part::getWebsite, Part::setWebsite);
        binder.bind(productSheetUrl, Part::getProductSheetUrl, Part::setProductSheetUrl);
        binder.bind(glAccount, Part::getGlAccount, Part::setGlAccount);
        binder.bind(createdBy, Part::getCreatedBy, Part::setCreatedBy);
        binder.bind(relation, Part::getRelation, Part::setRelation);
        binder.bind(dimensions, Part::getDimensions, Part::setDimensions);
        binder.bind(taxClass, Part::getTaxClass, Part::setTaxClass);
        binder.bind(usageUnit, Part::getUsageUnit, Part::setUsageUnit);
        binder.bind(handler, Part::getHandler, Part::setHandler);
        binder.bind(vehicleModel, Part::getVehicleModel, Part::setVehicleModel);
        binder.bind(brakeDiscSpec, Part::getBrakeDiscSpec, Part::setBrakeDiscSpec);
        // Date fields
        binder.bind(supportStartDate, Part::getSupportStartDate, Part::setSupportStartDate);
        binder.bind(supportEndDate, Part::getSupportEndDate, Part::setSupportEndDate);
        binder.bind(salesEndDate, Part::getSalesEndDate, Part::setSalesEndDate);
        // Booleans
        binder.bind(active, Part::isActive, Part::setActive);
        binder.bind(usd, Part::getUsd, Part::setUsd);
        binder.bind(divisible, Part::getDivisible, Part::setDivisible);

        // --- Converters for numeric fields ---
        // BigDecimal fields
        configureBigDecimalBinding(price, Part::getPrice, Part::setPrice);
        configureBigDecimalBinding(costPrice, Part::getCostPrice, Part::setCostPrice);
        configureBigDecimalBinding(masterPartsCost, Part::getMasterPartsCost, Part::setMasterPartsCost);
        configureBigDecimalBinding(mpdCost, Part::getMpdCost, Part::setMpdCost);
        configureBigDecimalBinding(doverCost, Part::getDoverCost, Part::setDoverCost);
        configureBigDecimalBinding(weight, Part::getWeight, Part::setWeight);
        configureBigDecimalBinding(commissionRate, Part::getCommissionRate, Part::setCommissionRate);

        // Integer fields
        configureIntegerBinding(quantityInStock, Part::getQuantityInStock, Part::setQuantityInStock);
        configureIntegerBinding(quantityPerUnit, Part::getQuantityPerUnit, Part::setQuantityPerUnit);
        configureIntegerBinding(reorderLevel, Part::getReorderLevel, Part::setReorderLevel);
        configureIntegerBinding(quantityInDemand, Part::getQuantityInDemand, Part::setQuantityInDemand);
        
        // Add fields to form (order roughly grouped)
        add(
            partNumber, name, category, description,
            manufacturer, vendor, vendorPartNumber, manufacturerPartNumber,
            masterPartsNumber, masterPartsCost,
            mpdNumber, mpdCost,
            doverNumber, doverCost,
            price, costPrice, quantityInStock, quantityPerUnit, reorderLevel, quantityInDemand,
            usd, usageUnit,
            weight, commissionRate,
            vehicleModel, brakeDiscSpec, handler, divisible,
            supportStartDate, supportEndDate, salesEndDate,
            website, productSheetUrl, glAccount, taxClass, dimensions, relation, createdBy, imageUrl,
            active,
            createButtonsLayout()
        );
    }
    
    private void configureBigDecimalBinding(NumberField field, Function<Part, BigDecimal> getter, BiConsumer<Part, BigDecimal> setter) {
        binder.forField(field)
                .withConverter(
                        value -> value != null ? BigDecimal.valueOf(value) : null,
                        value -> value != null ? value.doubleValue() : null,
                        "Invalid number")
                .bind(bean -> getter.apply(bean), (bean, value) -> setter.accept(bean, value));
    }

    private void configureIntegerBinding(NumberField field, Function<Part, Integer> getter, BiConsumer<Part, Integer> setter) {
        binder.forField(field)
                .withConverter(
                        value -> value != null ? value.intValue() : null,
                        value -> value != null ? value.doubleValue() : null,
                        "Invalid number")
                .bind(bean -> getter.apply(bean), (bean, value) -> setter.accept(bean, value));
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