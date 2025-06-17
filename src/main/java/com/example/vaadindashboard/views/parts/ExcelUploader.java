package com.example.vaadindashboard.views.parts;

import com.example.vaadindashboard.util.ExcelHelperNew;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.server.StreamResource;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ExcelUploader extends VerticalLayout {
    private static final Logger logger = Logger.getLogger(ExcelUploader.class.getName());
    
    private final Upload upload;
    private final MemoryBuffer buffer;
    private final Button downloadTemplateButton;
    private final Consumer<InputStream> fileProcessor;
    private final ProgressBar progressBar;
    private final Div statusLabel;
    
    public ExcelUploader(Consumer<InputStream> fileProcessor) {
        this.fileProcessor = fileProcessor;
        this.buffer = new MemoryBuffer();
        this.upload = new Upload(buffer);
        this.progressBar = new ProgressBar();
        this.statusLabel = new Div();
        
        // Set up the component
        setWidth("100%");
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        setPadding(true);
        setSpacing(true);
        
        // Configure upload
        upload.setAcceptedFileTypes(
            ".xlsx", 
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        );
        upload.setMaxFileSize(10 * 1024 * 1024); // 10MB limit
        
        // Create drop label with icon and instructions
        Div dropLabel = new Div(
            createUploadIcon(),
            new Div(new H3("Drag and drop your Excel file here")),
            new Div(new Paragraph("or click to browse your files")),
            new Div(new Paragraph("Supports .xlsx format"))
        );
        dropLabel.addClassName("upload-drop-label");
        upload.setDropLabel(dropLabel);
        
        // Configure progress bar
        progressBar.setIndeterminate(false);
        progressBar.setVisible(false);
        progressBar.setWidth("100%");
        
        // Configure status label
        statusLabel.setVisible(false);
        statusLabel.addClassName("upload-status");
        
        // Handle upload events
        setupUploadListeners();
        
        // Create download template button
        downloadTemplateButton = new Button("Download Excel Template", new Icon(VaadinIcon.DOWNLOAD));
        downloadTemplateButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        downloadTemplateButton.addClickListener(e -> downloadTemplate());
        
        // Layout
        setAlignItems(Alignment.CENTER);
        setSpacing(true);
        setPadding(false);
        
        // Add components
        add(
            upload,
            progressBar,
            statusLabel,
            new Div(new Paragraph("Don't have a template?")),
            downloadTemplateButton
        );
        
        // Styling
        addClassName("excel-uploader");
        getStyle()
            .set("border", "2px dashed var(--lumo-contrast-20pct)")
            .set("border-radius", "var(--lumo-border-radius-m)")
            .set("padding", "var(--lumo-space-l)")
            .set("margin", "var(--lumo-space-m) 0");
            
        // Add CSS
        getElement().getStyle().set("cursor", "pointer");
    }
    
    private void setupUploadListeners() {
        upload.addSucceededListener(event -> handleFileUpload());
        
        upload.addFileRejectedListener(event -> {
            showError("File rejected: " + event.getErrorMessage());
            statusLabel.setText("File rejected: " + event.getErrorMessage());
            statusLabel.setVisible(true);
            progressBar.setVisible(false);
        });
        
        upload.addFailedListener(event -> {
            showError("Upload failed: " + event.getReason().getMessage());
            statusLabel.setText("Upload failed: " + event.getReason().getMessage());
            statusLabel.setVisible(true);
            progressBar.setVisible(false);
        });
        
        upload.addStartedListener(event -> {
            progressBar.setValue(0);
            progressBar.setVisible(true);
            statusLabel.setText("Uploading file...");
            statusLabel.setVisible(true);
        });
        
        upload.addProgressListener(event -> {
            if (event.getContentLength() > 0) {
                double progress = (double) event.getReadBytes() / event.getContentLength();
                progressBar.setValue(progress);
                statusLabel.setText(String.format("Uploading: %.0f%%", progress * 100));
            }
        });
    }
    
    private void handleFileUpload() {
        try {
            InputStream inputStream = buffer.getInputStream();
            if (inputStream == null) {
                showError("No file data received");
                return;
            }
            
            // Update status
            statusLabel.setText("Processing file...");
            progressBar.setIndeterminate(true);
            
            // Get UI reference for thread-safe operations
            UI ui = UI.getCurrent();
            
            // Process file in a separate thread to avoid blocking UI
            new Thread(() -> {
                try {
                    // Process the file
                    fileProcessor.accept(inputStream);
                    
                    // Update UI on the UI thread
                    ui.access(() -> {
                        closeParentDialog();
                        showSuccess("File processed successfully");
                        resetUpload();
                    });
                } catch (Exception e) {
                    logger.log(Level.SEVERE, "Error processing file", e);
                    ui.access(() -> {
                        showError("Error processing file: " + e.getMessage());
                        statusLabel.setText("Error: " + e.getMessage());
                        statusLabel.setVisible(true);
                        progressBar.setVisible(false);
                    });
                }
            }).start();
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error reading uploaded file", e);
            showError("Error reading file: " + e.getMessage());
            statusLabel.setText("Error: " + e.getMessage());
            statusLabel.setVisible(true);
            progressBar.setVisible(false);
        }
    }
    
    private void resetUpload() {
        progressBar.setVisible(false);
        progressBar.setIndeterminate(false);
        statusLabel.setVisible(false);
        upload.clearFileList();
    }
    
    private void closeParentDialog() {
        getParent().ifPresent(parent -> {
            if (parent instanceof Dialog) {
                ((Dialog) parent).close();
            }
        });
    }
    
    private Icon createUploadIcon() {
        Icon icon = VaadinIcon.UPLOAD.create();
        icon.setSize("48px");
        icon.getStyle()
            .set("color", "var(--lumo-primary-color)")
            .set("margin-bottom", "var(--lumo-space-s)");
        return icon;
    }
    
    private void showSuccess(String message) {
        Notification notification = new Notification(
            message,
            5000,
            Notification.Position.TOP_END
        );
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        notification.open();
    }
    
    private void showError(String message) {
        Notification notification = new Notification(
            message,
            8000,
            Notification.Position.TOP_END
        );
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
        notification.open();
    }
    
    private void downloadTemplate() {
        try {
            // Generate a sample Excel template
            byte[] excelData = ExcelHelperNew.generateTemplate().readAllBytes();
            
            // Create a stream resource with the Excel data
            StreamResource resource = new StreamResource("parts_template_" + LocalDate.now() + ".xlsx", 
                () -> new ByteArrayInputStream(excelData));
            resource.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            
            // Create a temporary anchor element to trigger the download
            Anchor downloadLink = new Anchor(resource, "");
            downloadLink.setId("template-download-link-" + System.currentTimeMillis());
            downloadLink.getElement().setAttribute("download", true);
            downloadLink.getStyle().set("display", "none");
            
            // Add the anchor to the UI and click it programmatically
            getElement().appendChild(downloadLink.getElement());
            getUI().ifPresent(ui -> {
                ui.getPage().executeJs(
                    "const link = arguments[0];" +
                    "link.click();" +
                    "setTimeout(() => { " +
                    "  if (link.parentNode) link.parentNode.removeChild(link);" +
                    "}, 1000);", 
                    downloadLink.getElement()
                );
            });
            
            showSuccess("Template downloaded successfully");
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error generating template", e);
            showError("Error generating template: " + e.getMessage());
        }
    }
}