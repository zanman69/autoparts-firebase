package com.example.vaadindashboard.util;

import com.example.vaadindashboard.model.Part;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class ExcelHelperNew {
    public static final String TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    private static final String SHEET = "Parts";
    
    // Define the headers array that matches the column mapping
    private static final String[] HEADERS = {
        "Part Number", "Product Name", "Description", "Product Category", "Active",
        "MASTERPARTS PN", "MASTERPARTS Cost", "MPD PN", "MPD Cost", "Dover PN", "Dover Cost",
        "Manufacturer", "Vendor Name", "Vendor Part No", "Mfr Part No", "Serial No",
        "Vehicle Model", "BRAKE DISC SPEC", "Weight", "Dimensions",
        "Unit Price", "Cost Price", "USD", "Commission Rate", "Tax Class",
        "Usage Unit", "Qty/Unit", "Qty. in Stock", "Reorder Level", "Qty. in Demand",
        "Handler", "Divisible",
        "Support Start Date", "Support Expiry Date", "Sales End Date",
        "Website", "Product Sheet", "GL Account", "Created By", "Relation",
        "Product Image", "Unique Identifier"
    };
    
    // Map Excel column names to entity field names
    private static final Map<String, String> COLUMN_MAPPING = new HashMap<>();
    
    static {
        // Basic Information
        COLUMN_MAPPING.put("Part Number", "partNumber");
        COLUMN_MAPPING.put("Product Name", "name");
        COLUMN_MAPPING.put("Description", "description");
        COLUMN_MAPPING.put("Product Category", "category");
        COLUMN_MAPPING.put("Active", "active");
        
        // Master Parts Information
        COLUMN_MAPPING.put("MASTERPARTS PN", "masterPartsNumber");
        COLUMN_MAPPING.put("MASTERPARTS Cost", "masterPartsCost");
        COLUMN_MAPPING.put("MPD PN", "mpdNumber");
        COLUMN_MAPPING.put("MPD Cost", "mpdCost");
        COLUMN_MAPPING.put("Dover PN", "doverNumber");
        COLUMN_MAPPING.put("Dover Cost", "doverCost");
        
        // Product Information
        COLUMN_MAPPING.put("Manufacturer", "manufacturer");
        COLUMN_MAPPING.put("Vendor Name", "vendor");
        COLUMN_MAPPING.put("Vendor Part No", "vendorPartNumber");
        COLUMN_MAPPING.put("Mfr Part No", "manufacturerPartNumber");
        COLUMN_MAPPING.put("Serial No", "serialNumber");
        COLUMN_MAPPING.put("Vehicle Model", "vehicleModel");
        COLUMN_MAPPING.put("BRAKE DISC SPEC", "brakeDiscSpec");
        COLUMN_MAPPING.put("Weight", "weight");
        COLUMN_MAPPING.put("Dimensions", "dimensions");
        
        // Pricing & Inventory
        COLUMN_MAPPING.put("Unit Price", "price");
        COLUMN_MAPPING.put("Cost Price", "costPrice");
        COLUMN_MAPPING.put("USD", "usd");
        COLUMN_MAPPING.put("Commission Rate", "commissionRate");
        COLUMN_MAPPING.put("Tax Class", "taxClass");
        COLUMN_MAPPING.put("Usage Unit", "usageUnit");
        COLUMN_MAPPING.put("Qty/Unit", "quantityPerUnit");
        COLUMN_MAPPING.put("Qty. in Stock", "quantityInStock");
        COLUMN_MAPPING.put("Reorder Level", "reorderLevel");
        COLUMN_MAPPING.put("Qty. in Demand", "quantityInDemand");
        COLUMN_MAPPING.put("Handler", "handler");
        COLUMN_MAPPING.put("Divisible", "divisible");
        
        // Dates
        COLUMN_MAPPING.put("Support Start Date", "supportStartDate");
        COLUMN_MAPPING.put("Support Expiry Date", "supportEndDate");
        COLUMN_MAPPING.put("Sales End Date", "salesEndDate");
        
        // Additional Info
        COLUMN_MAPPING.put("Website", "website");
        COLUMN_MAPPING.put("Product Sheet", "productSheetUrl");
        COLUMN_MAPPING.put("GL Account", "glAccount");
        COLUMN_MAPPING.put("Created By", "createdBy");
        COLUMN_MAPPING.put("Relation", "relation");
        COLUMN_MAPPING.put("Product Image", "imageUrl");
        COLUMN_MAPPING.put("Unique Identifier", "uniqueIdentifier");
        
        // Aliases and alternative column names
        COLUMN_MAPPING.put("PartNumber", "partNumber");
        COLUMN_MAPPING.put("ProductName", "name");
        COLUMN_MAPPING.put("Name", "name"); // Added this alias
    }

    public static ByteArrayInputStream generateTemplate() {
        try (Workbook workbook = new XSSFWorkbook(); 
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            
            Sheet sheet = workbook.createSheet(SHEET);
            
            // Create header row
            Row headerRow = sheet.createRow(0);
            
            // Add headers to the first row
            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(HEADERS[i]);
            }
            
            // Auto-size columns
            for (int i = 0; i < HEADERS.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // Write the workbook to the output stream
            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate Excel template: " + e.getMessage(), e);
        }
    }
    
    public static boolean hasExcelFormat(MultipartFile file) {
        return file != null && TYPE.equals(file.getContentType());
    }

    public static List<Part> excelToParts(InputStream is) {
        try (Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheet(SHEET);
            if (sheet == null) {
                sheet = workbook.getSheetAt(0);
            }
            
            // Read header row to map column indices
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IllegalArgumentException("The Excel file is empty or has no header row");
            }
            
            // Map column headers to their indices
            Map<String, Integer> columnIndices = new HashMap<>();
            for (Cell cell : headerRow) {
                String header = getCellValueAsString(cell).trim();
                columnIndices.put(header, cell.getColumnIndex());
            }
            
            // Check for required columns - using correct column names
            if (!columnIndices.containsKey("Part Number") || 
                (!columnIndices.containsKey("Product Name") && !columnIndices.containsKey("Name"))) {
                throw new IllegalArgumentException("Required columns 'Part Number' and 'Product Name' (or 'Name') must be present in the Excel file");
            }
            
            List<Part> parts = new ArrayList<>();
            int rowNumber = 1; // Start from 1 to account for header row
            
            for (Row currentRow : sheet) {
                // Skip header row
                if (rowNumber == 1) {
                    rowNumber++;
                    continue;
                }
                
                try {
                    Part part = new Part();
                    
                    // Basic Information
                    part.setPartNumber(getCellStringValue(currentRow, columnIndices, "Part Number"));
                    
                    // Try "Product Name" first, then fall back to "Name"
                    String name = getCellStringValue(currentRow, columnIndices, "Product Name");
                    if (name == null || name.trim().isEmpty()) {
                        name = getCellStringValue(currentRow, columnIndices, "Name");
                    }
                    part.setName(name);
                    
                    part.setDescription(getCellStringValue(currentRow, columnIndices, "Description"));
                    part.setCategory(getCellStringValue(currentRow, columnIndices, "Product Category"));
                    part.setActive(getCellBooleanValue(currentRow, columnIndices, "Active", true));
                    
                    // Master Parts Information
                    part.setMasterPartsNumber(getCellStringValue(currentRow, columnIndices, "MASTERPARTS PN"));
                    part.setMasterPartsCost(getCellBigDecimalValue(currentRow, columnIndices, "MASTERPARTS Cost"));
                    part.setMpdNumber(getCellStringValue(currentRow, columnIndices, "MPD PN"));
                    part.setMpdCost(getCellBigDecimalValue(currentRow, columnIndices, "MPD Cost"));
                    part.setDoverNumber(getCellStringValue(currentRow, columnIndices, "Dover PN"));
                    part.setDoverCost(getCellBigDecimalValue(currentRow, columnIndices, "Dover Cost"));
                    
                    // Product Information
                    part.setManufacturer(getCellStringValue(currentRow, columnIndices, "Manufacturer"));
                    part.setVendor(getCellStringValue(currentRow, columnIndices, "Vendor Name"));
                    part.setVendorPartNumber(getCellStringValue(currentRow, columnIndices, "Vendor Part No"));
                    part.setManufacturerPartNumber(getCellStringValue(currentRow, columnIndices, "Mfr Part No"));
                    part.setSerialNumber(getCellStringValue(currentRow, columnIndices, "Serial No"));
                    part.setVehicleModel(getCellStringValue(currentRow, columnIndices, "Vehicle Model"));
                    part.setBrakeDiscSpec(getCellStringValue(currentRow, columnIndices, "BRAKE DISC SPEC"));
                    part.setWeight(getCellBigDecimalValue(currentRow, columnIndices, "Weight"));
                    part.setDimensions(getCellStringValue(currentRow, columnIndices, "Dimensions"));
                    
                    // Pricing & Inventory - Fixed column names
                    part.setPrice(getCellBigDecimalValue(currentRow, columnIndices, "Unit Price"));
                    part.setCostPrice(getCellBigDecimalValue(currentRow, columnIndices, "Cost Price"));
                    part.setUsd(getCellBooleanValue(currentRow, columnIndices, "USD", false));
                    part.setCommissionRate(getCellBigDecimalValue(currentRow, columnIndices, "Commission Rate"));
                    part.setTaxClass(getCellStringValue(currentRow, columnIndices, "Tax Class"));
                    part.setUsageUnit(getCellStringValue(currentRow, columnIndices, "Usage Unit"));
                    part.setQuantityPerUnit(getCellIntegerValue(currentRow, columnIndices, "Qty/Unit"));
                    part.setQuantityInStock(getCellIntegerValue(currentRow, columnIndices, "Qty. in Stock"));
                    part.setReorderLevel(getCellIntegerValue(currentRow, columnIndices, "Reorder Level"));
                    part.setQuantityInDemand(getCellIntegerValue(currentRow, columnIndices, "Qty. in Demand"));
                    part.setHandler(getCellStringValue(currentRow, columnIndices, "Handler"));
                    part.setDivisible(getCellBooleanValue(currentRow, columnIndices, "Divisible", false));
                    
                    // Dates
                    part.setSupportStartDate(getCellLocalDateValue(currentRow, columnIndices, "Support Start Date"));
                    part.setSupportEndDate(getCellLocalDateValue(currentRow, columnIndices, "Support Expiry Date"));
                    part.setSalesEndDate(getCellLocalDateValue(currentRow, columnIndices, "Sales End Date"));
                    
                    // Additional Info
                    part.setWebsite(getCellStringValue(currentRow, columnIndices, "Website"));
                    part.setProductSheetUrl(getCellStringValue(currentRow, columnIndices, "Product Sheet"));
                    part.setGlAccount(getCellStringValue(currentRow, columnIndices, "GL Account"));
                    part.setCreatedBy(getCellStringValue(currentRow, columnIndices, "Created By"));
                    part.setRelation(getCellStringValue(currentRow, columnIndices, "Relation"));
                    part.setImageUrl(getCellStringValue(currentRow, columnIndices, "Product Image"));
                    part.setUniqueIdentifier(getCellStringValue(currentRow, columnIndices, "Unique Identifier"));
                    
                    // Set timestamps
                    part.setCreatedAt(LocalDateTime.now());
                    part.setUpdatedAt(LocalDateTime.now());
                    
                    // Validate required fields
                    if (part.getPartNumber() == null || part.getPartNumber().trim().isEmpty()) {
                        throw new IllegalArgumentException("Part number is required in row " + (rowNumber + 1));
                    }
                    if (part.getName() == null || part.getName().trim().isEmpty()) {
                        throw new IllegalArgumentException("Name is required in row " + (rowNumber + 1));
                    }
                    
                    parts.add(part);
                } catch (Exception e) {
                    throw new IllegalArgumentException("Error processing row " + (rowNumber + 1) + ": " + e.getMessage(), e);
                }
                
                rowNumber++;
            }
            
            if (parts.isEmpty()) {
                throw new IllegalArgumentException("The uploaded file contains no valid data rows");
            }
            
            return parts;
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse Excel file: " + e.getMessage(), e);
        }
    }

    public static ByteArrayInputStream partsToExcel(List<Part> parts) {
        try (Workbook workbook = new XSSFWorkbook(); 
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            
            Sheet sheet = workbook.createSheet(SHEET);
            
            // Create header row
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(HEADERS[i]);
            }
            
            // Create data rows
            int rowIdx = 1;
            for (Part part : parts) {
                Row row = sheet.createRow(rowIdx++);
                
                int cellIdx = 0;
                // Basic Information
                row.createCell(cellIdx++).setCellValue(part.getPartNumber());
                row.createCell(cellIdx++).setCellValue(part.getName());
                setCellValue(row, cellIdx++, part.getDescription());
                setCellValue(row, cellIdx++, part.getCategory());
                row.createCell(cellIdx++).setCellValue(part.isActive());
                
                // Master Parts Information
                setCellValue(row, cellIdx++, part.getMasterPartsNumber());
                setCellValue(row, cellIdx++, part.getMasterPartsCost());
                setCellValue(row, cellIdx++, part.getMpdNumber());
                setCellValue(row, cellIdx++, part.getMpdCost());
                setCellValue(row, cellIdx++, part.getDoverNumber());
                setCellValue(row, cellIdx++, part.getDoverCost());
                
                // Product Information
                setCellValue(row, cellIdx++, part.getManufacturer());
                setCellValue(row, cellIdx++, part.getVendor());
                setCellValue(row, cellIdx++, part.getVendorPartNumber());
                setCellValue(row, cellIdx++, part.getManufacturerPartNumber());
                setCellValue(row, cellIdx++, part.getSerialNumber());
                setCellValue(row, cellIdx++, part.getVehicleModel());
                setCellValue(row, cellIdx++, part.getBrakeDiscSpec());
                setCellValue(row, cellIdx++, part.getWeight());
                setCellValue(row, cellIdx++, part.getDimensions());
                
                // Pricing & Inventory
                setCellValue(row, cellIdx++, part.getPrice());
                setCellValue(row, cellIdx++, part.getCostPrice());
                setCellValue(row, cellIdx++, part.getUsd() != null ? part.getUsd() : false);
                setCellValue(row, cellIdx++, part.getCommissionRate());
                setCellValue(row, cellIdx++, part.getTaxClass());
                setCellValue(row, cellIdx++, part.getUsageUnit());
                setCellValue(row, cellIdx++, part.getQuantityPerUnit());
                setCellValue(row, cellIdx++, part.getQuantityInStock());
                setCellValue(row, cellIdx++, part.getReorderLevel());
                setCellValue(row, cellIdx++, part.getQuantityInDemand());
                setCellValue(row, cellIdx++, part.getHandler());
                setCellValue(row, cellIdx++, part.getDivisible() != null ? part.getDivisible() : false);
                
                // Dates
                setCellValue(row, cellIdx++, part.getSupportStartDate());
                setCellValue(row, cellIdx++, part.getSupportEndDate());
                setCellValue(row, cellIdx++, part.getSalesEndDate());
                
                // Additional Info
                setCellValue(row, cellIdx++, part.getWebsite());
                setCellValue(row, cellIdx++, part.getProductSheetUrl());
                setCellValue(row, cellIdx++, part.getGlAccount());
                setCellValue(row, cellIdx++, part.getCreatedBy());
                setCellValue(row, cellIdx++, part.getRelation());
                setCellValue(row, cellIdx++, part.getImageUrl());
                setCellValue(row, cellIdx, part.getUniqueIdentifier());
            }
            
            // Auto-size columns
            for (int i = 0; i < HEADERS.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate Excel file: " + e.getMessage(), e);
        }
    }
    
    // Helper methods for reading cell values
    private static String getCellStringValue(Row row, Map<String, Integer> columnIndices, String header) {
        Integer colIndex = columnIndices.get(header);
        if (colIndex == null) return null;
        
        Cell cell = row.getCell(colIndex, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        return cell != null ? getCellValueAsString(cell) : null;
    }
    
    private static Integer getCellIntegerValue(Row row, Map<String, Integer> columnIndices, String header) {
        String value = getCellStringValue(row, columnIndices, header);
        if (value == null || value.trim().isEmpty()) return null;
        
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    private static BigDecimal getCellBigDecimalValue(Row row, Map<String, Integer> columnIndices, String header) {
        String value = getCellStringValue(row, columnIndices, header);
        if (value == null || value.trim().isEmpty()) return null;
        
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    private static Boolean getCellBooleanValue(Row row, Map<String, Integer> columnIndices, String header, boolean defaultValue) {
        String value = getCellStringValue(row, columnIndices, header);
        if (value == null || value.trim().isEmpty()) return defaultValue;
        
        String lowerValue = value.trim().toLowerCase();
        return lowerValue.equals("true") || lowerValue.equals("yes") || lowerValue.equals("y") || lowerValue.equals("1");
    }
    
    private static LocalDate getCellLocalDateValue(Row row, Map<String, Integer> columnIndices, String header) {
        Integer colIndex = columnIndices.get(header);
        if (colIndex == null) return null;
        
        Cell cell = row.getCell(colIndex, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) return null;
        
        try {
            if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                return cell.getLocalDateTimeCellValue().toLocalDate();
            } else {
                String value = getCellValueAsString(cell);
                return value != null && !value.trim().isEmpty() ? LocalDate.parse(value.trim()) : null;
            }
        } catch (Exception e) {
            return null;
        }
    }
    
    // Helper methods for setting cell values
    private static void setCellValue(Row row, int cellIndex, Object value) {
        if (value == null) {
            row.createCell(cellIndex, CellType.BLANK);
            return;
        }
        
        Cell cell = row.createCell(cellIndex);
        
        if (value instanceof String) {
            cell.setCellValue((String) value);
        } else if (value instanceof Number) {
            if (value instanceof Integer || value instanceof Long) {
                cell.setCellValue(((Number) value).longValue());
            } else {
                cell.setCellValue(((Number) value).doubleValue());
            }
        } else if (value instanceof Boolean) {
            cell.setCellValue((Boolean) value);
        } else if (value instanceof LocalDate) {
            cell.setCellValue(java.sql.Date.valueOf((LocalDate) value));
        } else if (value instanceof LocalDateTime) {
            cell.setCellValue(java.sql.Timestamp.valueOf((LocalDateTime) value));
        } else {
            cell.setCellValue(value.toString());
        }
    }
    
    private static String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toString();
                } else {
                    // Remove trailing .0 for whole numbers
                    double num = cell.getNumericCellValue();
                    if (num == (long) num) {
                        return String.format("%d", (long) num);
                    } else {
                        return String.format("%s", num);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return "";
            default:
                return "";
        }
    }
}