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
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ExcelHelper {
    public static String TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    static String[] HEADERs = {
        "Part Number", "Name", "Description", "Category", 
        "Price", "Quantity in Stock", "Active"
    };
    static String SHEET = "Parts";

    public static boolean hasExcelFormat(MultipartFile file) {
        return TYPE.equals(file.getContentType());
    }

    public static List<Part> excelToParts(InputStream is) {
        try (Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheet(SHEET);
            if (sheet == null) {
                sheet = workbook.getSheetAt(0);
            }
            Iterator<Row> rows = sheet.iterator();
            List<Part> parts = new ArrayList<>();
            int rowNumber = 0;
            
            while (rows.hasNext()) {
                Row currentRow = rows.next();
                // Skip header row
                if (rowNumber == 0) {
                    rowNumber++;
                    continue;
                }
                
                try {
                    Part part = new Part();
                    int cellIdx = 0;
                    
                    // Process each cell in the row
                    for (Cell currentCell : currentRow) {
                        switch (cellIdx) {
                            case 0:
                                part.setPartNumber(getCellValueAsString(currentCell));
                                break;
                            case 1:
                                part.setName(getCellValueAsString(currentCell));
                                break;
                            case 2:
                                part.setDescription(getCellValueAsString(currentCell));
                                break;
                            case 3:
                                part.setCategory(getCellValueAsString(currentCell));
                                break;
                            case 4: {
                                double price = getCellValueAsDouble(currentCell);
                                if (price < 0) {
                                    throw new IllegalArgumentException("Price cannot be negative in row " + (rowNumber + 1));
                                }
                                part.setPrice(BigDecimal.valueOf(price));
                                break;
                            }
                            case 5: {
                                int quantity = (int) getCellValueAsDouble(currentCell);
                                if (quantity < 0) {
                                    throw new IllegalArgumentException("Quantity cannot be negative in row " + (rowNumber + 1));
                                }
                                part.setQuantityInStock(quantity);
                                break;
                            }
                            case 6: {
                                // Always set to true for imports to ensure parts are visible by default
                                part.setActive(true);
                                break;
                            }
                            default:
                                break;
                        }
                        cellIdx++;
                    }
                    
                    // Validate required fields
                    if (part.getPartNumber() == null || part.getPartNumber().trim().isEmpty()) {
                        throw new IllegalArgumentException("Part number is required in row " + (rowNumber + 1));
                    }
                    if (part.getName() == null || part.getName().trim().isEmpty()) {
                        throw new IllegalArgumentException("Name is required in row " + (rowNumber + 1));
                    }
                    
                    parts.add(part);
                } catch (IllegalArgumentException e) {
                    // Re-throw with row number information
                    throw new RuntimeException("Error in row " + (rowNumber + 1) + ": " + e.getMessage(), e);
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

    private static String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        // Use DataFormatter to handle all cell types properly
        DataFormatter formatter = new DataFormatter();
        return formatter.formatCellValue(cell).trim();
    }

    private static double getCellValueAsDouble(Cell cell) {
        if (cell == null) {
            return 0.0;
        }
        switch (cell.getCellType()) {
            case NUMERIC:
                return cell.getNumericCellValue();
            case STRING:
                try {
                    return Double.parseDouble(cell.getStringCellValue().trim());
                } catch (NumberFormatException e) {
                    return 0.0;
                }
            case BOOLEAN:
                return cell.getBooleanCellValue() ? 1.0 : 0.0;
            default:
                return 0.0;
        }
    }

    public static ByteArrayInputStream partsToExcel(List<Part> parts) {
        try (Workbook workbook = new XSSFWorkbook(); 
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            
            Sheet sheet = workbook.createSheet(SHEET);
            
            // Create header row
            Row headerRow = sheet.createRow(0);
            for (int col = 0; col < HEADERs.length; col++) {
                Cell cell = headerRow.createCell(col);
                cell.setCellValue(HEADERs[col]);
            }
            
            // Create data rows
            int rowIdx = 1;
            for (Part part : parts) {
                Row row = sheet.createRow(rowIdx++);
                
                row.createCell(0).setCellValue(part.getPartNumber() != null ? part.getPartNumber() : "");
                row.createCell(1).setCellValue(part.getName() != null ? part.getName() : "");
                row.createCell(2).setCellValue(part.getDescription() != null ? part.getDescription() : "");
                row.createCell(3).setCellValue(part.getCategory() != null ? part.getCategory() : "");
                row.createCell(4).setCellValue(part.getPrice() != null ? part.getPrice().doubleValue() : 0.0);
                row.createCell(5).setCellValue(part.getQuantityInStock() != null ? part.getQuantityInStock() : 0);
                row.createCell(6).setCellValue(part.isActive() ? "Yes" : "No");
                
                // Auto-size columns for better readability
                for (int i = 0; i < HEADERs.length; i++) {
                    sheet.autoSizeColumn(i);
                }
            }
            
            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("Failed to export to Excel file: " + e.getMessage());
        }
    }
}
