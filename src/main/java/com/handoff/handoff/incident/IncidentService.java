package com.handoff.handoff.incident;

import com.handoff.handoff.exception.InvalidTransitionException;
import com.handoff.handoff.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;

    public IncidentService(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> getAllIncidents() {
        return incidentRepository.findAll().stream()
                .map(IncidentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public IncidentResponse getIncidentById(Long id) {
        return IncidentResponse.from(findOrThrow(id));
    }

    @Transactional
    public IncidentResponse createIncident(IncidentRequest request) {
        Incident incident = new Incident();
        incident.setTitle(request.title());
        incident.setDescription(request.description());
        incident.setSeverity(request.severity());
        incident.setStatus(IncidentStatus.TO_DO);
        return IncidentResponse.from(incidentRepository.save(incident));
    }

    @Transactional
    public IncidentResponse updateStatus(Long id, UpdateStatusRequest request) {
        Incident incident = findOrThrow(id);
        IncidentStatus current = incident.getStatus();
        IncidentStatus next = request.status();

        if (!current.canTransitionTo(next)) {
            throw new InvalidTransitionException("Cannot move incident from " + current + " to " + next);
        }
        incident.setStatus(next);
        return IncidentResponse.from(incident);
    }

    private Incident findOrThrow(Long id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Incident not found: " + id));
    }
}