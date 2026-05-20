// BedOOSController.java
package com.bedmaster.module.module_6.controller;

import com.bedmaster.module.module_6.dto.*;
import com.bedmaster.module.module_6.service.BedOOSService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bed-oos")
@RequiredArgsConstructor
public class BedOOSController {
    private final BedOOSService bedOOSService;

    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER','EVS','CHARGE_NURSE','OPERATIONS')")
    @GetMapping
    public ResponseEntity<List<BedOOSResponseDTO>> getAllActive() {
        return ResponseEntity.ok(bedOOSService.getAllActiveOOS());
    }

    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER')")
    @PostMapping
    public ResponseEntity<BedOOSResponseDTO> createOOS(@Valid @RequestBody CreateBedOOSDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bedOOSService.createBedOOS(dto));
    }

    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER')")
    @PostMapping("/{id}/release")
    public ResponseEntity<BedOOSResponseDTO> releaseOOS(@PathVariable Long id, @Valid @RequestBody ReleaseBedOOSDTO dto) {
        return ResponseEntity.ok(bedOOSService.releaseBedOOS(id, dto));
    }
}


