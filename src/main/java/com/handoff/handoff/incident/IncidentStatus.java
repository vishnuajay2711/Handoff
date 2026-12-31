package com.handoff.handoff.incident;

public enum IncidentStatus {
    TO_DO("To Do"),
    IN_PROGRESS("In Progress"),
    DONE("Done");

    private final String displayName;

    IncidentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }

    public boolean canTransitionTo(IncidentStatus next) {
        return switch (this) {
            case TO_DO       -> next == IN_PROGRESS;
            case IN_PROGRESS -> next == DONE || next == TO_DO;
            case DONE        -> next == IN_PROGRESS;
        };
    }

    public boolean isUnresolved() { return this != DONE; }
}
