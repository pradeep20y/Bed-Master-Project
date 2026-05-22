package com.bedmaster.module.module_6.controller;
import com.bedmaster.module.module_6.dto.*;
import com.bedmaster.module.module_6.service.CleanRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Cleaning Requests", description = "Endpoints for managing the EVS cleaning workflow — creating, starting, and completing bed clean requests.")
@RestController
@RequestMapping("/api/clean-requests")
@RequiredArgsConstructor
public class CleanRequestController {
    private final CleanRequestService cleanRequestService;

    @Operation(summary = "List all clean requests", description = "Returns every clean request currently tracked by the system across all statuses.")
    @PreAuthorize("hasAnyRole('ADMIN','EVS','BED_MANAGER','CHARGE_NURSE','OPERATIONS')")
    @GetMapping
    public ResponseEntity<List<CleanRequestResponseDTO>> getAll() {
        return ResponseEntity.ok(cleanRequestService.getAllCleanRequests());
    }

    @Operation(summary = "Create a clean request", description = "Submits a new EVS cleaning request for a bed and returns the created record in PENDING state.")
    @PreAuthorize("hasAnyRole('ADMIN','EVS','BED_MANAGER','CHARGE_NURSE')")
    @PostMapping
    public ResponseEntity<CleanRequestResponseDTO> create(@Valid @RequestBody CreateCleanRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cleanRequestService.createCleanRequest(dto));
    }

    @Operation(summary = "Start a clean request", description = "Transitions a pending clean request into the IN_PROGRESS state and records the EVS worker handling it.")
    @PreAuthorize("hasAnyRole('ADMIN','EVS','BED_MANAGER')")
    @PostMapping("/{id}/start")
    public ResponseEntity<CleanRequestResponseDTO> start(
            @PathVariable Long id,
            @Valid @RequestBody StartCleanDTO dto) {
        return ResponseEntity.ok(cleanRequestService.startClean(id, dto));
    }

    @Operation(summary = "Complete a clean request", description = "Marks an in-progress clean request as COMPLETED, freeing the bed for new assignments.")
    @PreAuthorize("hasAnyRole('ADMIN','EVS','BED_MANAGER')")
    @PostMapping("/{id}/complete")
    public ResponseEntity<CleanRequestResponseDTO> complete(
            @PathVariable Long id,
            @Valid @RequestBody CompleteCleanDTO dto) {
        return ResponseEntity.ok(cleanRequestService.completeClean(id, dto));
    }
}