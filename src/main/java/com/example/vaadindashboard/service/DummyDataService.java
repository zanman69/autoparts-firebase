package com.example.vaadindashboard.service;

import com.example.vaadindashboard.model.*;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DummyDataService {
    private final AtomicLong partIdCounter = new AtomicLong(1000);
    private final AtomicLong supplierIdCounter = new AtomicLong(100);
    private final AtomicLong backorderIdCounter = new AtomicLong(1000);
    
    private final List<Part> dummyParts = new ArrayList<>();
    private final List<Supplier> dummySuppliers = new ArrayList<>();
    private final List<SupplierPart> dummySupplierParts = new ArrayList<>();
    private final List<Backorder> dummyBackorders = new ArrayList<>();
    private final List<PartSupersession> dummySupersessions = new ArrayList<>();

    @PostConstruct
    public void init() {
        createDummyParts();
        createDummySuppliers();
        createDummySupplierParts();
        createDummyBackorders();
        createDummySupersessions();
    }

    private void createDummyParts() {
        // Create parts with proper constructor and set required fields
        Part brakePads = new Part();
        brakePads.setId(partIdCounter.incrementAndGet());
        brakePads.setPartNumber("BRK-1001");
        brakePads.setName("Brake Pads - Front");
        brakePads.setDescription("Front brake pads for most passenger vehicles");
        // Note: No setReorderPoint in the model, using default values
        brakePads.setPrice(new BigDecimal("29.99"));
        brakePads.setQuantityInStock(45);
        brakePads.setActive(true);
        brakePads.setCreatedAt(LocalDateTime.now());
        
        Part rotors = new Part();
        rotors.setId(partIdCounter.incrementAndGet());
        rotors.setPartNumber("BRK-1002");
        rotors.setName("Brake Rotors - Front");
        rotors.setDescription("Front brake rotors for most passenger vehicles");
        rotors.setPrice(new BigDecimal("59.99"));
        rotors.setQuantityInStock(22);
        rotors.setActive(true);
        rotors.setCreatedAt(LocalDateTime.now());
        
        Part oilFilter = new Part();
        oilFilter.setId(partIdCounter.incrementAndGet());
        oilFilter.setPartNumber("FLT-2001");
        oilFilter.setName("Oil Filter");
        oilFilter.setDescription("Standard oil filter for most vehicles");
        oilFilter.setPrice(new BigDecimal("8.99"));
        oilFilter.setQuantityInStock(120);
        oilFilter.setActive(true);
        oilFilter.setCreatedAt(LocalDateTime.now());
        
        dummyParts.add(brakePads);
        dummyParts.add(rotors);
        dummyParts.add(oilFilter);
    }

    private void createDummySuppliers() {
        Supplier autoPartsInc = new Supplier();
        autoPartsInc.setId(supplierIdCounter.incrementAndGet());
        autoPartsInc.setName("AutoParts Inc");
        // Note: No setContactName in the model, using contactEmail and contactPhone
        autoPartsInc.setContactEmail("john@autoparts.com");
        autoPartsInc.setContactPhone("555-0101");
        autoPartsInc.setWebsite("https://www.autopartsinc.com");
        autoPartsInc.setCreatedAt(LocalDateTime.now());
        
        Supplier globalAuto = new Supplier();
        globalAuto.setId(supplierIdCounter.incrementAndGet());
        globalAuto.setName("Global Auto");
        globalAuto.setContactEmail("sarah@globalauto.com");
        globalAuto.setContactPhone("555-0102");
        globalAuto.setWebsite("https://www.globalauto.com");
        globalAuto.setCreatedAt(LocalDateTime.now());
        
        dummySuppliers.add(autoPartsInc);
        dummySuppliers.add(globalAuto);
    }

    private void createDummySupplierParts() {
        if (dummySuppliers.isEmpty() || dummyParts.isEmpty()) {
            return;
        }
        
        // Link parts to suppliers with different prices and lead times
        SupplierPart supplierPart1 = new SupplierPart();
        supplierPart1.setSupplier(dummySuppliers.get(0));
        supplierPart1.setPart(dummyParts.get(0));
        supplierPart1.setSupplierPartNumber("AP-BRK1001");
        supplierPart1.setPrice(new BigDecimal("25.99"));
        supplierPart1.setLeadTimeDays(2);
        supplierPart1.setPrimarySupplier(true);
        // Note: No setMinOrderQuantity or setCreatedAt in SupplierPart
        
        dummySupplierParts.add(supplierPart1);
    }

    private void createDummyBackorders() {
        if (dummyParts.isEmpty()) {
            return;
        }
        
        // Create a customer for the backorder
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setFirstName("John");
        customer.setLastName("Doe");
        customer.setEmail("john.doe@example.com");
        customer.setPhone("555-1234");
        
        // Create a product for the backorder item
        Product product = new Product();
        product.setId(1L);
        product.setPartNumber("PROD-001");
        product.setProductName(dummyParts.get(0).getName());
        product.setDescription(dummyParts.get(0).getDescription());
        product.setUnitPrice(dummyParts.get(0).getPrice());
        product.setQtyInStock(dummyParts.get(0).getQuantityInStock());
        product.setProductActive(true);
        product.setCreatedTime(LocalDateTime.now());
        product.setModifiedTime(LocalDateTime.now());
        
        // Create a backorder
        Backorder backorder = new Backorder();
        backorder.setId(backorderIdCounter.incrementAndGet());
        backorder.setOrderNumber("BO-" + backorderIdCounter.get());
        backorder.setCustomer(customer);
        backorder.setOrderDate(LocalDate.now().minusDays(2));
        backorder.setStatus(OrderStatus.PROCESSING);
        
        // Create backorder items
        BackorderItem item = new BackorderItem();
        item.setId(1L);
        item.setBackorder(backorder);
        item.setProduct(product);
        item.setQuantity(2);
        item.setUnitPrice(new BigDecimal("29.99"));
        
        // Add item to backorder
        backorder.addItem(item);
        
        dummyBackorders.add(backorder);
    }

    private void createDummySupersessions() {
        if (dummyParts.size() < 2) {
            return;
        }
        
        PartSupersession supersession = new PartSupersession();
        supersession.setPart(dummyParts.get(0));
        supersession.setSupersededPart(dummyParts.get(1));
        supersession.setReason("Newer model");
        supersession.setEffectiveDate(LocalDateTime.now());
        supersession.setCreatedAt(LocalDateTime.now());
        
        dummySupersessions.add(supersession);
        // Add more supersessions as needed...
    }

    // Getters for all dummy data lists
    public List<Part> getDummyParts() { return new ArrayList<>(dummyParts); }
    public List<Supplier> getDummySuppliers() { return new ArrayList<>(dummySuppliers); }
    public List<SupplierPart> getDummySupplierParts() { return new ArrayList<>(dummySupplierParts); }
    public List<Backorder> getDummyBackorders() { return new ArrayList<>(dummyBackorders); }
    public List<PartSupersession> getDummySupersessions() { return new ArrayList<>(dummySupersessions); }
}
