package com.example.vaadindashboard.views.parts;

import com.example.vaadindashboard.model.Part;
import com.example.vaadindashboard.model.PartSupersession;
import com.example.vaadindashboard.service.PartService;
import com.example.vaadindashboard.service.PartSupersessionService;
import com.example.vaadindashboard.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.data.domain.PageRequest;

@PageTitle("Part Supersessions | Auto Parts Management")
@Route(value = "parts/supersessions", layout = MainLayout.class)
public class PartSupersessionsView extends VerticalLayout {

    private final PartSupersessionService supersessionService;
    private final PartService partService;
    private final Grid<PartSupersession> grid = new Grid<>(PartSupersession.class, false);

    public PartSupersessionsView(PartSupersessionService supersessionService, PartService partService) {
        this.supersessionService = supersessionService;
        this.partService = partService;
        
        addClassName("part-supersessions-view");
        setSizeFull();
        
        configureGrid();
        add(
            new H2("Part Supersessions"),
            createToolbar(),
            grid
        );
        
        updateList();
    }
    
    private void configureGrid() {
        grid.addClassName("part-supersessions-grid");
        grid.setSizeFull();
        
        grid.addColumn(ps -> ps.getPart().getPartNumber()).setHeader("Current Part");
        grid.addColumn(ps -> ps.getPart().getName()).setHeader("Description");
        grid.addColumn(ps -> ps.getSupersededPart().getPartNumber()).setHeader("Superseded Part");
        grid.addColumn(PartSupersession::getReason).setHeader("Reason");
        grid.addColumn(ps -> ps.getEffectiveDate() != null ? 
            ps.getEffectiveDate().toLocalDate().toString() : "").setHeader("Effective Date");
        
        grid.getColumns().forEach(col -> col.setAutoWidth(true));
    }
    
    private HorizontalLayout createToolbar() {
        Button addButton = new Button("Add Supersession");
        addButton.addClickListener(e -> showSupersessionDialog());
        
        HorizontalLayout toolbar = new HorizontalLayout(addButton);
        toolbar.addClassName("toolbar");
        return toolbar;
    }
    
    private Select<Part> currentPartSelect;
    private Select<Part> supersededPartSelect;
    
    private void showSupersessionDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Add New Supersession");
        
        currentPartSelect = new Select<>();
        currentPartSelect.setLabel("Current Part");
        currentPartSelect.setItemLabelGenerator(Part::getPartNumber);
        
        supersededPartSelect = new Select<>();
        supersededPartSelect.setLabel("Superseded Part");
        supersededPartSelect.setItemLabelGenerator(Part::getPartNumber);
        
        currentPartSetItems();
        supersededPartSetItems();
        
        TextField reasonField = new TextField("Reason");
        
        Button saveButton = new Button("Save", e -> {
            Part currentPart = currentPartSelect.getValue();
            Part supersededPart = supersededPartSelect.getValue();
            String reason = reasonField.getValue();
            
            if (currentPart != null && supersededPart != null && !reason.isBlank()) {
                PartSupersession supersession = new PartSupersession();
                supersession.setPart(currentPart);
                supersession.setSupersededPart(supersededPart);
                supersession.setReason(reason);
                supersession.setEffectiveDate(java.time.LocalDateTime.now());
                
                supersessionService.create(supersession);
                updateList();
                dialog.close();
            }
        });
        
        Button cancelButton = new Button("Cancel", e -> dialog.close());
        
        dialog.add(
            new VerticalLayout(
                currentPartSelect,
                supersededPartSelect,
                reasonField
            ),
            new HorizontalLayout(saveButton, cancelButton)
        );
        
        dialog.open();
    }
    
    private void currentPartSetItems() {
        currentPartSelect.setItems(partService.findAll());
    }
    
    private void supersededPartSetItems() {
        supersededPartSelect.setItems(partService.findAll());
    }
    
    private void updateList() {
        grid.setItems(supersessionService.findAll(PageRequest.of(0, 100)).getContent());
    }
}
