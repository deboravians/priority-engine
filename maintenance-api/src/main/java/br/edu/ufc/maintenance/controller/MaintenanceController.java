package br.edu.ufc.maintenance.controller;

import br.edu.priority.core.SelectionResult;
import br.edu.ufc.maintenance.dto.MaintenanceRequest;
import br.edu.ufc.maintenance.model.Ticket;
import br.edu.ufc.maintenance.service.MaintenanceService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceController {

    private final MaintenanceService service;

    public MaintenanceController(MaintenanceService service) {
        this.service = service;
    }

    @GetMapping("/examples")
    public MaintenanceRequest examples() {
        return service.examples();
    }

    @PostMapping("/prioritize")
    public SelectionResult<Ticket> prioritize(@Valid @RequestBody MaintenanceRequest request) {
        return service.prioritize(request);
    }
}
