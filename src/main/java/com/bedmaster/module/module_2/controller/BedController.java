package com.bedmaster.module.module_2.controller;

import com.bedmaster.module.module_2.dto.BedReadinessResponseDTO;
import com.bedmaster.module.module_2.dto.BedRequestDTO;
import com.bedmaster.module.module_2.dto.BedResponseDTO;
import com.bedmaster.module.module_2.dto.BedStatusUpdateDTO;
import com.bedmaster.module.module_2.dto.RoutingBedDTO;
import com.bedmaster.module.module_2.service.BedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Bed APIs",
        description = "Operations related to hospital beds and readiness"
)
@RestController
@RequestMapping("/api/beds")
public class BedController {

    private final BedService bedService;

    public BedController(BedService bedService) {
        this.bedService = bedService;
    }

    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER')")
    @Operation(
            summary = "Update bed status",
            description = "Updates the status of a bed (AVAILABLE / OCCUPIED / OOS / CLEANING)"
    )
    @PatchMapping("/{bedId}/status")
    public BedResponseDTO updateBedStatus(
            @Parameter(description = "Bed ID", example = "300")
            @PathVariable Long bedId,
            @Valid @RequestBody BedStatusUpdateDTO request) {

        return bedService.updateBedStatus(bedId, request.getStatus());
    }

    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER','CHARGE_NURSE','OPERATIONS','ADMISSIONS')")
    @Operation(
            summary = "Get beds by room",
            description = "Returns all beds under a given room"
    )
    @GetMapping
    public List<BedResponseDTO> getBedsByRoom(
            @Parameter(description = "Room ID", example = "200")
            @RequestParam Long roomId) {

        return bedService.getBedsByRoom(roomId);
    }

    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER','CHARGE_NURSE')")
    @Operation(
            summary = "Get available beds for routing",
            description = "Returns all AVAILABLE beds with room policy and unit type for the routing engine"
    )
    @GetMapping("/available-for-routing")
    public List<RoutingBedDTO> getAvailableBedsForRouting() {
        return bedService.getAvailableBedsForRouting();
    }

    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER','CHARGE_NURSE')")
    @Operation(
            summary = "Check bed readiness",
            description = "Returns whether a bed is ready for patient assignment"
    )
    @GetMapping("/{bedId}/readiness")
    public BedReadinessResponseDTO checkBedReadiness(
            @Parameter(description = "Bed ID", example = "300")
            @PathVariable Long bedId) {

        return bedService.checkBedReadiness(bedId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Create a new bed",
            description = "Creates a bed under a room with bed type and status"
    )
    @PostMapping
    public BedResponseDTO createBed(@Valid @RequestBody BedRequestDTO dto) {
        return bedService.createBed(dto);
    }
}
