package com.bedmaster.module.module_7.controller;

import com.bedmaster.module.module_7.dto.DischargePlanRequestDTO;
import com.bedmaster.module.module_7.dto.DischargePlanResponseDTO;
import com.bedmaster.module.module_7.service.DischargePlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Discharge Plans", description = "Endpoints for creating, retrieving, updating, and removing patient discharge plans.")
@RestController
@RequestMapping("/discharge")
public class DischargePlanController {

    private final DischargePlanService service;

    public DischargePlanController(DischargePlanService service) {
        this.service = service;
    }

    @Operation(summary = "Create a discharge plan", description = "Creates a new discharge plan for a patient stay using the supplied request payload.")
    @PreAuthorize("hasAnyRole('ADMIN','CHARGE_NURSE','BED_MANAGER')")
    @PostMapping
    public ResponseEntity<DischargePlanResponseDTO> create(@RequestBody DischargePlanRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createPlan(dto));
    }

    @Operation(summary = "List all discharge plans", description = "Returns every discharge plan currently stored in the system.")
    @PreAuthorize("hasAnyRole('ADMIN','CHARGE_NURSE','BED_MANAGER','ADMISSIONS','OPERATIONS')")
    @GetMapping
    public ResponseEntity<List<DischargePlanResponseDTO>> getAll() {
        return ResponseEntity.ok(service.getAllPlans());
    }

    @Operation(summary = "Get discharge plan by ID", description = "Retrieves a single discharge plan by its unique identifier.")
    @PreAuthorize("hasAnyRole('ADMIN','CHARGE_NURSE','BED_MANAGER','ADMISSIONS','OPERATIONS')")
    @GetMapping("/{id}")
    public ResponseEntity<DischargePlanResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getPlanById(id));
    }

    @Operation(summary = "Update a discharge plan", description = "Replaces the contents of an existing discharge plan identified by ID with the supplied payload.")
    @PreAuthorize("hasAnyRole('ADMIN','CHARGE_NURSE','BED_MANAGER')")
    @PutMapping("/{id}")
    public ResponseEntity<DischargePlanResponseDTO> update(@PathVariable Long id,
                                                           @RequestBody DischargePlanRequestDTO dto) {
        return ResponseEntity.ok(service.   updatePlan(id, dto));
    }

    @Operation(summary = "Delete a discharge plan", description = "Permanently removes the discharge plan with the given ID.")
    @PreAuthorize("hasAnyRole('ADMIN','CHARGE_NURSE','BED_MANAGER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deletePlan(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Delete all discharge plans", description = "Admin-only destructive operation that removes every discharge plan from the system.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/all")
    public ResponseEntity<Void> deleteAll() {
        service.deleteAllPlans();
        return ResponseEntity.noContent().build();
    }
}
