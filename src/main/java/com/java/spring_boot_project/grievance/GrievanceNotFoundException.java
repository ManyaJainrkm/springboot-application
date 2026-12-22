package com.java.spring_boot_project.grievance;

import java.util.UUID;

public class GrievanceNotFoundException extends RuntimeException {
    public GrievanceNotFoundException(UUID id) {
        super("No grievance with id " + id);
    }
}
