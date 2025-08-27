package com.example.vaadindashboard.views.parts;

import java.time.LocalDateTime;

public class PartSupersessionDTO {
    private Long id;
    private String partNumber;
    private String partName;
    private String supersededPartNumber;
    private String reason;
    private LocalDateTime effectiveDate;

    public PartSupersessionDTO(Long id, String partNumber, String partName, String supersededPartNumber, String reason, LocalDateTime effectiveDate) {
        this.id = id;
        this.partNumber = partNumber;
        this.partName = partName;
        this.supersededPartNumber = supersededPartNumber;
        this.reason = reason;
        this.effectiveDate = effectiveDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPartNumber() { return partNumber; }
    public void setPartNumber(String partNumber) { this.partNumber = partNumber; }
    public String getPartName() { return partName; }
    public void setPartName(String partName) { this.partName = partName; }
    public String getSupersededPartNumber() { return supersededPartNumber; }
    public void setSupersededPartNumber(String supersededPartNumber) { this.supersededPartNumber = supersededPartNumber; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public LocalDateTime getEffectiveDate() { return effectiveDate; }
    public void setEffectiveDate(LocalDateTime effectiveDate) { this.effectiveDate = effectiveDate; }
}
