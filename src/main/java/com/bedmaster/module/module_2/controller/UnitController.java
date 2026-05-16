package com.bedmaster.module.module_2.controller;

import com.bedmaster.module.module_2.dto.UnitRequestDTO;
import com.bedmaster.module.module_2.dto.UnitResponseDTO;
import com.bedmaster.module.module_2.dto.UnitStatusUpdateDTO;
import com.bedmaster.module.module_2.service.UnitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Unit APIs",
        description = "Operations related to hospital units within a facility"
)
@RestController
@RequestMapping("/api/units")
public class UnitController {

    private final UnitService unitService;

    public UnitController(UnitService unitService) {
        this.unitService = unitService;
    }

    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER')")
    @Operation(
            summary = "Update unit status",
            description = "Updates the status of a unit (ACTIVE / INACTIVE / MAINTENANCE)"
    )
    @PatchMapping("/{unitId}/status")
    public UnitResponseDTO updateUnitStatus(
            @Parameter(description = "Unit ID", example = "100")
            @PathVariable Long unitId,
            @Valid @RequestBody UnitStatusUpdateDTO request) {

        return unitService.updateUnitStatus(unitId, request.getStatus());
    }

    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER','CHARGE_NURSE','OPERATIONS')")
    @Operation(
            summary = "Get units by facility",
            description = "Returns all units under a given facility"
    )
    @GetMapping
    public List<UnitResponseDTO> getUnitsByFacility(
            @Parameter(description = "Facility ID", example = "10")
            @RequestParam Long facilityId) {

        return unitService.getUnitsByFacility(facilityId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Create a new unit",
            description = "Creates a unit under a facility with specialty, capacity, and status"
    )
    @PostMapping
    public UnitResponseDTO createUnit(@Valid @RequestBody UnitRequestDTO dto) {
        return unitService.createUnit(dto);
    }
}