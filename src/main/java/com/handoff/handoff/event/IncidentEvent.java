package com.handoff.handoff.event;

import java.time.Instant;

public record IncidentEvent(String type, Long incidentId, String detail, Instant occurredAt) {

    public static IncidentEvent of(String type, Long incidentId, String detail) {
        return new IncidentEvent(type, incidentId, detail, Instant.now());
    }

    public String toJson() {
        return String.format(
                "{\"type\":\"%s\",\"incidentId\":%d,\"detail\":\"%s\",\"occurredAt\":\"%s\"}",
                type, incidentId, detail, occurredAt);
    }
}