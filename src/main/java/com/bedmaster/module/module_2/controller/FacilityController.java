package com.bedmaster.module.module_2.controller;

import com.bedmaster.module.module_2.dto.FacilityRequestDTO;
import com.bedmaster.module.module_2.dto.FacilityResponseDTO;
import com.bedmaster.module.module_2.service.FacilityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Facility APIs",
        description = "Operations related to hospital facilities"
)
@RestController
@RequestMapping("/api/facilities")
public class FacilityController {

    private final FacilityService facilityService;

    public FacilityController(FacilityService facilityService) {
        this.facilityService = facilityService;
    }

    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER','CHARGE_NURSE','OPERATIONS')")
    @Operation(
            summary = "Get all facilities",
            description = "Returns the list of all hospital facilities"
    )
    @GetMapping
    public List<FacilityResponseDTO> getAllFacilities() {
        return facilityService.getAllFacilities();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Create a new facility",
            description = "Creates a hospital facility with name, campus, and status"
    )
    @PostMapping
    public FacilityResponseDTO createFacility(
            @Valid @RequestBody FacilityRequestDTO dto) {
        return facilityService.saveFacility(dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Delete a facility",
            description = "Cascades through and removes the facility's units, rooms, and beds."
    )
    @DeleteMapping("/{facilityId}")
    public ResponseEntity<Void> deleteFacility(
            @Parameter(description = "Facility ID", example = "10")
            @PathVariable Long facilityId) {
        facilityService.deleteFacility(facilityId);
        return ResponseEntity.noContent().build();
    }
}
