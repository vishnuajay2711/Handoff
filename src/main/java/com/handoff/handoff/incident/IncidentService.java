package com.handoff.handoff.incident;

import com.handoff.handoff.exception.InvalidTransitionException;
import com.handoff.handoff.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import com.handoff.handoff.event.IncidentEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.handoff.handoff.exception.ConflictException;
import com.handoff.handoff.user.User;
import com.handoff.handoff.user.UserRepository;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final ApplicationEventPublisher events;
    private final UserRepository userRepository;

    public IncidentService(IncidentRepository incidentRepository,
                           UserRepository userRepository,
                           ApplicationEventPublisher events) {
        this.incidentRepository = incidentRepository;
        this.userRepository = userRepository;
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

    @Transactional
    public IncidentResponse assign(Long incidentId, AssignRequest request) {
        Incident incident = findOrThrow(incidentId);

        if (!incident.getStatus().isUnresolved()) {              // the helper we wrote on Day 1 finally earns its place
            throw new ConflictException("Cannot assign a DONE incident");
        }

        User assignee = userRepository.findById(request.assigneeId())
                .orElseThrow(() -> new NotFoundException("User not found: " + request.assigneeId()));

        incident.setAssignee(assignee);   // dirty checking writes assignee_id at commit; no save() needed

        // The detail uses the id, not the name: our hand-built JSON would break if a name contained a quote
        events.publishEvent(IncidentEvent.of("INCIDENT_ASSIGNED", incident.getId(),
                "assigneeId=" + assignee.getId()));

        return IncidentResponse.from(incident);
    }
}