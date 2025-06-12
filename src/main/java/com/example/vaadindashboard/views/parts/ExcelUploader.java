package com.example.vaadindashboard.views.parts;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.server.StreamResource;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.function.Consumer;

public class ExcelUploader extends HorizontalLayout {
    
    private final Upload upload;
    private final MemoryBuffer buffer;
    private final Button downloadTemplateButton;
    
    public ExcelUploader(Consumer<InputStream> fileProcessor) {
        this.buffer = new MemoryBuffer();
        this.upload = new Upload(buffer);
        
        // Configure upload
        upload.setAcceptedFileTypes(".xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        upload.setMaxFileSize(5 * 1024 * 1024); // 5MB limit
        upload.setDropLabel(new Div(createUploadIcon(), new Div("Drop Excel file here or click to browse")));
        
        // Handle successful upload
        upload.addSucceededListener(event -> {
            try {
                fileProcessor.accept(buffer.getInputStream());
                showSuccess("File uploaded and processed successfully!");
            } catch (Exception e) {
                showError("Error processing file: " + e.getMessage());
            } finally {
                upload.clearFileList();
            }
        });
        
        // Handle upload errors
        upload.addFileRejectedListener(event -> {
            showError(event.getErrorMessage());
        });
        
        // Create download template button
        downloadTemplateButton = new Button("Download Template", new Icon(VaadinIcon.DOWNLOAD));
        downloadTemplateButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        downloadTemplateButton.addClickListener(e -> downloadTemplate());
        
        // Layout
        setAlignItems(Alignment.CENTER);
        setSpacing(true);
        add(upload, downloadTemplateButton);
        
        // Styling
        getStyle().set("border", "2px dashed #ccc")
                 .set("border-radius", "4px")
                 .set("padding", "1rem")
                 .set("margin-bottom", "1rem");
    }
    
    private Icon createUploadIcon() {
        Icon icon = VaadinIcon.UPLOAD.create();
        icon.getStyle().set("margin-right", "0.5em");
        return icon;
    }
    
    private void showSuccess(String message) {
        Notification notification = Notification.show(message, 3000, Notification.Position.TOP_END);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }
    
    private void showError(String message) {
        Notification notification = Notification.show(message, 5000, Notification.Position.TOP_END);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
    
    private void downloadTemplate() {
        // Create a simple CSV template with headers and example data
        String templateContent = "Part Number,Name,Description,Category,Price,Quantity in Stock,Active\n"
            + "ABC123,Example Brake Pads,High performance brake pads for all models,Brakes,49.99,25,Yes";
        
        // Create a stream resource with the template content
        StreamResource resource = new StreamResource("parts_template.csv", 
            () -> new ByteArrayInputStream(templateContent.getBytes()));
        resource.setContentType("text/csv");
        
        // Create a temporary anchor element to trigger the download
        Anchor downloadLink = new Anchor(resource, "");
        downloadLink.setId("template-download-link");
        downloadLink.getElement().setAttribute("download", true);
        
        // Add the anchor to the UI and click it programmatically
        getElement().appendChild(downloadLink.getElement());
        getUI().ifPresent(ui -> {
            ui.getPage().executeJs(
                "document.getElementById('template-download-link').click();" +
                "setTimeout(() => { " +
                "  var elem = document.getElementById('template-download-link');" +
                "  if (elem) elem.parentNode.removeChild(elem);" +
                "}, 1000);"
            );
        });
        
        // Show success notification
        Notification notification = new Notification(
            "Template downloaded successfully. Please fill in your parts data and upload the file.",
            5000,
            Notification.Position.TOP_END
        );
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        notification.open();
    }
}
