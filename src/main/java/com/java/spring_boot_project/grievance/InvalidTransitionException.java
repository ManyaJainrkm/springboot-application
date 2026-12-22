package com.java.spring_boot_project.grievance;

public class InvalidTransitionException extends RuntimeException {
    public InvalidTransitionException(GrievanceStatus from, GrievanceStatus to) {
        super("Cannot move a grievance from " + from + " to " + to + ". Allowed: " + from.next());
    }
}
