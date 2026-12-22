package com.java.spring_boot_project.grievance;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GrievanceRepository extends JpaRepository<Grievance, UUID> {
    Page<Grievance> findByStatus(GrievanceStatus status, Pageable pageable);
}
