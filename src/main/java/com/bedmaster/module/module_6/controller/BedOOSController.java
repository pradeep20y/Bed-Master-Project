// BedOOSController.java
package com.bedmaster.module.module_6.controller;

import com.bedmaster.module.module_6.dto.*;
import com.bedmaster.module.module_6.service.BedOOSService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Bed Out-of-Service", description = "Endpoints for creating, listing, and releasing bed out-of-service (OOS) records.")
@RestController
@RequestMapping("/api/bed-oos")
@RequiredArgsConstructor
public class BedOOSController {
    private final BedOOSService bedOOSService;

    @Operation(summary = "List active OOS records", description = "Returns all currently active bed out-of-service records across the facility.")
    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER','EVS','CHARGE_NURSE','OPERATIONS')")
    @GetMapping
    public ResponseEntity<List<BedOOSResponseDTO>> getAllActive() {
        return ResponseEntity.ok(bedOOSService.getAllActiveOOS());
    }

    @Operation(summary = "Create a bed OOS record", description = "Marks a bed as out-of-service with the supplied reason and expected duration, returning the created record.")
    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER')")
    @PostMapping
    public ResponseEntity<BedOOSResponseDTO> createOOS(@Valid @RequestBody CreateBedOOSDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bedOOSService.createBedOOS(dto));
    }

    @Operation(summary = "Release a bed from OOS", description = "Closes an active bed out-of-service record by its ID, returning the bed back to operational status.")
    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER')")
    @PostMapping("/{id}/release")
    public ResponseEntity<BedOOSResponseDTO> releaseOOS(@PathVariable Long id, @Valid @RequestBody ReleaseBedOOSDTO dto) {
        return ResponseEntity.ok(bedOOSService.releaseBedOOS(id, dto));
    }
}


