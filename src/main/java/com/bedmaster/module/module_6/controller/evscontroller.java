
package com.bedmaster.evs.controller;

import com.bedmaster.evs.dto.*;
        import com.bedmaster.evs.service.EvsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/evs")
@RequiredArgsConstructor

public class EvsController {
    private final EvsService evsService;

    @GetMapping("/ping")
    public String test(){
        return "Pong";
    }
    @PostMapping("/clean-requests")
    public ResponseEntity<CleanRequestResponseDTO> create(@Valid @RequestBody CreateCleanRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(evsService.createCleanRequest(dto));
    }

    @PostMapping("/clean-requests/{id}/start")
    public CleanRequestResponseDTO start(@PathVariable Long id, @Valid @RequestBody StartCleanDTO dto) {
        return evsService.startClean(id, dto);
    }

    @PostMapping("/clean-requests/{id}/complete")
    public CleanRequestResponseDTO complete(@PathVariable Long id, @Valid @RequestBody CompleteCleanDTO dto) {
        return evsService.completeClean(id, dto);
    }

    @PostMapping("/oos")
    public BedOOSResponseDTO createOOS(@Valid @RequestBody CreateBedOOSDTO dto) {
        return evsService.createBedOOS(dto);
    }

    @PostMapping("/oos/{id}/release")
    public BedOOSResponseDTO releaseOOS(@PathVariable Long id, @Valid @RequestBody ReleaseBedOOSDTO dto) {
        return evsService.releaseBedOOS(id, dto);
    }
}