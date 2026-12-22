package com.java.spring_boot_project.grievance;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grievances")
public class GrievanceController {

    public record FileRequest(
            @NotBlank @Size(max = 60) String category,
            @NotBlank @Size(max = 1000) String description,
            @NotBlank @Size(max = 60) String ward) {
    }

    public record StatusRequest(@NotNull GrievanceStatus status) {
    }

    private final GrievanceService service;

    public GrievanceController(GrievanceService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Grievance> file(@Valid @RequestBody FileRequest request) {
        Grievance created = service.file(request.category(), request.description(), request.ward());
        return ResponseEntity.created(URI.create("/api/grievances/" + created.getId())).body(created);
    }

    @GetMapping("/{id}")
    public Grievance get(@PathVariable UUID id) {
        return service.get(id);
    }

    @GetMapping
    public PagedModel<Grievance> search(
            @RequestParam(required = false) GrievanceStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return new PagedModel<>(service.search(status, pageable));
    }

    @PatchMapping("/{id}/status")
    public Grievance updateStatus(@PathVariable UUID id, @Valid @RequestBody StatusRequest request) {
        return service.updateStatus(id, request.status());
    }
}
