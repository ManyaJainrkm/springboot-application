package com.java.spring_boot_project.grievance;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GrievanceService {

    private final GrievanceRepository repository;

    public GrievanceService(GrievanceRepository repository) {
        this.repository = repository;
    }

    public Grievance file(String category, String description, String ward) {
        return repository.save(new Grievance(category, description, ward));
    }

    @Transactional(readOnly = true)
    public Grievance get(UUID id) {
        return repository.findById(id).orElseThrow(() -> new GrievanceNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Page<Grievance> search(GrievanceStatus status, Pageable pageable) {
        return status == null ? repository.findAll(pageable) : repository.findByStatus(status, pageable);
    }

    public Grievance updateStatus(UUID id, GrievanceStatus target) {
        Grievance grievance = get(id);
        grievance.moveTo(target);
        return grievance;
    }
}
