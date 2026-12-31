package com.handoff.handoff.incident;

import com.handoff.handoff.exception.InvalidTransitionException;
import com.handoff.handoff.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import com.handoff.handoff.event.IncidentEvent;
import org.springframework.context.ApplicationEventPublisher;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final ApplicationEventPublisher events;

    public IncidentService(IncidentRepository incidentRepository, ApplicationEventPublisher events) {
        this.incidentRepository = incidentRepository;
        this.events = events;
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

        Incident saved = incidentRepository.save(incident);   // now has an id from the DB

        events.publishEvent(IncidentEvent.of(                 // announce "something happened"
                "INCIDENT_CREATED", saved.getId(), "severity=" + saved.getSeverity()));

        return IncidentResponse.from(saved);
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

        events.publishEvent(IncidentEvent.of(                 // only reached if the transition was valid
                "STATUS_CHANGED", incident.getId(), current + " to " + next));

        return IncidentResponse.from(incident);
    }

    private Incident findOrThrow(Long id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Incident not found: " + id));
    }
}