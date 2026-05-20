package com.bedmaster.module.module_6.controller;
import com.bedmaster.module.module_6.dto.*;
import com.bedmaster.module.module_6.service.CleanRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clean-requests")
@RequiredArgsConstructor
public class CleanRequestController {
    private final CleanRequestService cleanRequestService;

    @PreAuthorize("hasAnyRole('ADMIN','EVS','BED_MANAGER','CHARGE_NURSE','OPERATIONS')")
    @GetMapping
    public ResponseEntity<List<CleanRequestResponseDTO>> getAll() {
        return ResponseEntity.ok(cleanRequestService.getAllCleanRequests());
    }

    @PreAuthorize("hasAnyRole('ADMIN','EVS','BED_MANAGER','CHARGE_NURSE')")
    @PostMapping
    public ResponseEntity<CleanRequestResponseDTO> create(@Valid @RequestBody CreateCleanRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cleanRequestService.createCleanRequest(dto));
    }

    @PreAuthorize("hasAnyRole('ADMIN','EVS','BED_MANAGER')")
    @PostMapping("/{id}/start")
    public ResponseEntity<CleanRequestResponseDTO> start(
            @PathVariable Long id,
            @Valid @RequestBody StartCleanDTO dto) {
        return ResponseEntity.ok(cleanRequestService.startClean(id, dto));
    }

    @PreAuthorize("hasAnyRole('ADMIN','EVS','BED_MANAGER')")
    @PostMapping("/{id}/complete")
    public ResponseEntity<CleanRequestResponseDTO> complete(
            @PathVariable Long id,
            @Valid @RequestBody CompleteCleanDTO dto) {
        return ResponseEntity.ok(cleanRequestService.completeClean(id, dto));
    }
}