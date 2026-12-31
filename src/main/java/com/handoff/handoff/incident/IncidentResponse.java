package com.handoff.handoff.incident;

import jakarta.validation.constraints.*;
import java.time.Instant;

public record IncidentResponse(
        Long id, String title, String description,
        Severity severity, IncidentStatus status,
        Long assigneeId, String assigneeName,          // new; null when unassigned
        Instant createdAt, Instant updatedAt
) {
    public static IncidentResponse from(Incident i) {
        return new IncidentResponse(i.getId(), i.getTitle(), i.getDescription(),
                i.getSeverity(), i.getStatus(),
                i.getAssignee() == null ? null : i.getAssignee().getId(),
                i.getAssignee() == null ? null : i.getAssignee().getName(),
                i.getCreatedAt(), i.getUpdatedAt());
    }
}