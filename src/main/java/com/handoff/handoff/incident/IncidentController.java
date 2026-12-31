package com.handoff.handoff.incident;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @GetMapping
    public List<IncidentResponse> getIncidents() {
        return incidentService.getAllIncidents();
    }

    @GetMapping("/{id}")
    public IncidentResponse getIncidentById(@PathVariable Long id) {
        return incidentService.getIncidentById(id);
    }

    @PostMapping
    public ResponseEntity<IncidentResponse> createIncident(
            @Valid @RequestBody IncidentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)     // 201 Created
                .body(incidentService.createIncident(request));
    }

    @PatchMapping("/{id}/status")
    public IncidentResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest request) {
        return incidentService.updateStatus(id, request);
    }

    @PutMapping("/{id}/assignee")   // PUT = "set this resource to this value" (idempotent: same call twice, same result)
    public IncidentResponse assign(@PathVariable Long id, @Valid @RequestBody AssignRequest request) {
        return incidentService.assign(id, request);
    }
}