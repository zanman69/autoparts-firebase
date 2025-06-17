package com.example.vaadindashboard.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "parts")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Part {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;
    
    @NotNull(message = "Part number is required")
    @Size(max = 50, message = "Part number must be less than 50 characters")
    @Column(name = "part_number", unique = true, length = 50, nullable = false)
    @EqualsAndHashCode.Include
    private String partNumber;
    
    @Size(max = 100, message = "Name must be less than 100 characters")
    @Column(length = 100)
    private String name;
    
    @Size(max = 500, message = "Description must be less than 500 characters")
    @Column(length = 500)
    private String description;
    
    @Size(max = 50, message = "Category must be less than 50 characters")
    @Column(length = 50)
    private String category;
    
    @DecimalMin(value = "0.0", inclusive = true, message = "Price cannot be negative")
    @Column(precision = 10, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;
    
    @Min(value = 0, message = "Quantity in stock cannot be negative")
    @Column(name = "quantity_in_stock")
    private Integer quantityInStock = 0;
    
    @Column
    private boolean active = true;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Master Parts Fields
    @Size(max = 50, message = "Master Parts PN must be less than 50 characters")
    @Column(name = "master_parts_pn", length = 50)
    private String masterPartsNumber;
    
    @DecimalMin(value = "0.0", message = "Master Parts Cost cannot be negative")
    @Digits(integer = 10, fraction = 2, message = "Master Parts Cost must have up to 2 decimal places")
    @Column(name = "master_parts_cost", precision = 12, scale = 2)
    private BigDecimal masterPartsCost;
    
    @Size(max = 50, message = "MPD PN must be less than 50 characters")
    @Column(name = "mpd_pn", length = 50)
    private String mpdNumber;
    
    @DecimalMin(value = "0.0", message = "MPD Cost cannot be negative")
    @Digits(integer = 10, fraction = 2, message = "MPD Cost must have up to 2 decimal places")
    @Column(name = "mpd_cost", precision = 12, scale = 2)
    private BigDecimal mpdCost;
    
    @Size(max = 50, message = "Dover PN must be less than 50 characters")
    @Column(name = "dover_pn", length = 50)
    private String doverNumber;
    
    @DecimalMin(value = "0.0", message = "Dover Cost cannot be negative")
    @Digits(integer = 10, fraction = 2, message = "Dover Cost must have up to 2 decimal places")
    @Column(name = "dover_cost", precision = 12, scale = 2)
    private BigDecimal doverCost;
    
    // Product Information
    @Size(max = 100, message = "Manufacturer must be less than 100 characters")
    @Column(length = 100)
    private String manufacturer;
    
    @Size(max = 50, message = "Vendor Name must be less than 50 characters")
    @Column(name = "vendor_name", length = 50)
    private String vendor;
    
    @Size(max = 100, message = "Vendor Part No must be less than 100 characters")
    @Column(name = "vendor_part_no", length = 100)
    private String vendorPartNumber;
    
    @Size(max = 100, message = "Mfr Part No must be less than 100 characters")
    @Column(name = "mfr_part_no", length = 100)
    private String manufacturerPartNumber;
    
    @Size(max = 50, message = "Serial No must be less than 50 characters")
    @Column(name = "serial_no", length = 50)
    private String serialNumber;
    
    @Size(max = 100, message = "Vehicle Model must be less than 100 characters")
    @Column(name = "vehicle_model", length = 100)
    private String vehicleModel;
    
    @Size(max = 50, message = "Brake Disc Spec must be less than 50 characters")
    @Column(name = "brake_disc_spec", length = 50)
    private String brakeDiscSpec;
    
    // Pricing & Inventory
    @DecimalMin(value = "0.0", message = "Cost Price cannot be negative")
    @Digits(integer = 10, fraction = 2, message = "Cost Price must have up to 2 decimal places")
    @Column(name = "cost_price", precision = 12, scale = 2)
    private BigDecimal costPrice;
    
    @Column(name = "usd")
    private Boolean usd = false;
    
    @Size(max = 20, message = "Usage Unit must be less than 20 characters")
    @Column(name = "usage_unit", length = 20)
    private String usageUnit;
    
    @Min(value = 0, message = "Qty/Unit cannot be negative")
    @Column(name = "qty_per_unit")
    private Integer quantityPerUnit;
    
    @Min(value = 0, message = "Reorder Level cannot be negative")
    @Column(name = "reorder_level")
    private Integer reorderLevel;
    
    @Min(value = 0, message = "Qty in Demand cannot be negative")
    @Column(name = "quantity_in_demand")
    private Integer quantityInDemand;
    
    @Size(max = 50, message = "Handler must be less than 50 characters")
    @Column(length = 50)
    private String handler;
    
    @Column
    private Boolean divisible = false;
    
    // Dates
    @Column(name = "support_start_date")
    private LocalDate supportStartDate;
    
    @Column(name = "support_expiry_date")
    private LocalDate supportEndDate;
    
    @Column(name = "sales_end_date")
    private LocalDate salesEndDate;
    
    // Additional Info
    @Size(max = 100, message = "Website must be less than 100 characters")
    @Column(length = 100)
    private String website;
    
    @Size(max = 255, message = "Product Sheet URL must be less than 255 characters")
    @Column(name = "product_sheet_url", length = 255)
    private String productSheetUrl;
    
    @Size(max = 50, message = "GL Account must be less than 50 characters")
    @Column(name = "gl_account", length = 50)
    private String glAccount;
    
    @Size(max = 100, message = "Created By must be less than 100 characters")
    @Column(name = "created_by", length = 100)
    private String createdBy;
    
    @Size(max = 100, message = "Relation must be less than 100 characters")
    @Column(length = 100)
    private String relation;
    
    @Size(max = 500, message = "Dimensions must be less than 500 characters")
    @Column(length = 500)
    private String dimensions;
    
    @DecimalMin(value = "0.0", message = "Weight cannot be negative")
    @Digits(integer = 10, fraction = 2, message = "Weight must have up to 2 decimal places")
    @Column(precision = 10, scale = 2)
    private BigDecimal weight;
    
    @DecimalMin(value = "0.0", message = "Commission Rate cannot be negative")
    @Digits(integer = 3, fraction = 2, message = "Commission Rate must be between 0 and 100 with up to 2 decimal places")
    @Column(name = "commission_rate", precision = 5, scale = 2)
    private BigDecimal commissionRate;
    
    @Size(max = 50, message = "Tax Class must be less than 50 characters")
    @Column(name = "tax_class", length = 50)
    private String taxClass;
    
    @Size(max = 255, message = "Product Image URL must be less than 255 characters")
    @Column(name = "image_url", length = 255)
    private String imageUrl;
    
    @Size(max = 100, message = "Unique Identifier must be less than 100 characters")
    @Column(name = "unique_identifier", length = 100, unique = true)
    private String uniqueIdentifier;
    
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.uniqueIdentifier == null) {
            this.uniqueIdentifier = java.util.UUID.randomUUID().toString();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
