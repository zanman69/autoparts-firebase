package com.example.vaadindashboard.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "part_number", length = 50, nullable = false)
    private String partNumber;
    
    @Column(name = "product_name", length = 255, nullable = false)
    private String productName;
    
    @Column(name = "masterparts_pn", length = 100)
    private String masterpartsPn;
    
    @Column(name = "masterparts_cost", precision = 15, scale = 4)
    private BigDecimal masterpartsCost = BigDecimal.ZERO;
    
    @Column(name = "mpd_pn", length = 100)
    private String mpdPn;
    
    @Column(name = "mpd_cost", precision = 15, scale = 4)
    private BigDecimal mpdCost = BigDecimal.ZERO;
    
    @Column(name = "dover_pn", length = 100)
    private String doverPn;
    
    @Column(name = "dover_cost", precision = 15, scale = 4)
    private BigDecimal doverCost = BigDecimal.ZERO;
    
    @Column(name = "product_no", length = 50)
    private String productNo;
    
    @Column(name = "product_active")
    private Boolean productActive = true;
    
    @Column(name = "product_category", length = 100)
    private String productCategory;
    
    @Column(name = "support_start_date")
    private LocalDate supportStartDate;
    
    @Column(name = "manufacturer", length = 255)
    private String manufacturer;
    
    @Column(name = "support_expiry_date")
    private LocalDate supportExpiryDate;
    
    @Column(name = "sales_end_date")
    private LocalDate salesEndDate;
    
    @Column(name = "vendor_name", length = 255)
    private String vendorName;
    
    @Column(length = 255)
    private String website;
    
    @Column(name = "vendor_part_no", length = 100)
    private String vendorPartNo;
    
    @Column(name = "mfr_part_no", length = 100)
    private String mfrPartNo;
    
    @Column(name = "product_sheet", length = 255)
    private String productSheet;
    
    @Column(name = "serial_no", length = 100)
    private String serialNo;
    
    @Column(name = "modified_time")
    private LocalDateTime modifiedTime;
    
    @Column(name = "gl_account", length = 100)
    private String glAccount;
    
    @Column(name = "created_time")
    private LocalDateTime createdTime;
    
    @Column(name = "created_by", length = 100)
    private String createdBy;
    
    @Column(length = 100)
    private String relation;
    
    @Column(length = 255)
    private String dimensions;
    
    @Column(name = "brake_disc_spec", length = 100)
    private String brakeDiscSpec;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal weight;
    
    @Column(name = "vehicle_model", length = 100)
    private String vehicleModel;
    
    @Column(name = "unit_price", precision = 15, scale = 2)
    private BigDecimal unitPrice = BigDecimal.ZERO;
    
    @Column(name = "commission_rate", precision = 5, scale = 2)
    private BigDecimal commissionRate;
    
    @Column(name = "tax_class", length = 50)
    private String taxClass;
    
    @Column(name = "cost_price", precision = 15, scale = 2)
    private BigDecimal costPrice = BigDecimal.ZERO;
    
    @Column(precision = 15, scale = 2)
    private BigDecimal usd = BigDecimal.ZERO;
    
    @Column(name = "usage_unit", length = 50)
    private String usageUnit;
    
    @Column(name = "qty_per_unit")
    private Integer qtyPerUnit = 1;
    
    @Column(name = "qty_in_stock")
    private Integer qtyInStock = 0;
    
    @Column(name = "reorder_level")
    private Integer reorderLevel = 0;
    
    @Column(length = 100)
    private String handler;
    
    @Column(name = "qty_in_demand")
    private Integer qtyInDemand = 0;
    
    @Column
    private Boolean divisible = false;
    
    @Column(name = "product_image", length = 255)
    private String productImage;
    
    @Lob
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "unique_identifier", length = 100)
    private String uniqueIdentifier;
    
    @Lob
    @Column(name = "additional_notes", columnDefinition = "TEXT")
    private String additionalNotes;
    
    // Helper methods for search functionality
    public String getDisplayPartNumber(String searchType) {
        return switch (searchType) {
            case "Internal PN" -> partNumber;
            case "Dover PN" -> doverPn != null ? doverPn : "";
            case "MPD PN" -> mpdPn != null ? mpdPn : "";
            case "Masterparts PN" -> masterpartsPn != null ? masterpartsPn : "";
            case "Product Name" -> productName;
            default -> partNumber;
        };
    }
}
