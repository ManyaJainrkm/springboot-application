package com.java.spring_boot_project.grievance;

import java.util.Set;

/** Lifecycle of a grievance. Each status knows which statuses may follow it. */
public enum GrievanceStatus {
    OPEN,
    ASSIGNED,
    RESOLVED,
    REJECTED,
    CLOSED;

    public Set<GrievanceStatus> next() {
        return switch (this) {
            case OPEN -> Set.of(ASSIGNED, REJECTED);
            case ASSIGNED -> Set.of(RESOLVED, REJECTED);
            // A citizen can reopen a grievance they are not satisfied with.
            case RESOLVED, REJECTED -> Set.of(OPEN, CLOSED);
            case CLOSED -> Set.of();
        };
    }

    public boolean canMoveTo(GrievanceStatus target) {
        return next().contains(target);
    }
}
