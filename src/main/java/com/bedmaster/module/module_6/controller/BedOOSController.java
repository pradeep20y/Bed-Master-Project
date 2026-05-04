// BedOOSController.java
package com.bedmaster.module.module_6.controller;

import com.bedmaster.module.module_6.dto.*;
import com.bedmaster.module.module_6.service.BedOOSService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bed-oos")
@RequiredArgsConstructor
public class BedOOSController {
    private final BedOOSService bedOOSService;

    @PostMapping
    public ResponseEntity<BedOOSResponseDTO> createOOS(@Valid @RequestBody CreateBedOOSDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bedOOSService.createBedOOS(dto));
    }

    @PostMapping("/{id}/release")
    public ResponseEntity<BedOOSResponseDTO> releaseOOS(@PathVariable Long id, @Valid @RequestBody ReleaseBedOOSDTO dto) {
        return ResponseEntity.ok(bedOOSService.releaseBedOOS(id, dto));
    }
}


