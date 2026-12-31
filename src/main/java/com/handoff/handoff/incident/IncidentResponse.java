package com.handoff.handoff.incident;

import java.time.Instant;

public record IncidentResponse(
        Long id, String title, String description,
        Severity severity, IncidentStatus status,
        Instant createdAt, Instant updatedAt
) {

    public static IncidentResponse from(Incident i) {
        return new IncidentResponse(i.getId(), i.getTitle(), i.getDescription(),
                i.getSeverity(), i.getStatus(), i.getCreatedAt(), i.getUpdatedAt());
    }
}