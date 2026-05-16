package com.bedmaster.module.module_7.controller;

import com.bedmaster.module.module_7.dto.DischargePlanRequestDTO;
import com.bedmaster.module.module_7.dto.DischargePlanResponseDTO;
import com.bedmaster.module.module_7.service.DischargePlanService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/discharge")
public class DischargePlanController {

    private final DischargePlanService service;

    public DischargePlanController(DischargePlanService service) {
        this.service = service;
    }

    @PreAuthorize("hasAnyRole('ADMIN','CHARGE_NURSE','BED_MANAGER')")
    @PostMapping
    public ResponseEntity<DischargePlanResponseDTO> create(@RequestBody DischargePlanRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createPlan(dto));
    }

    @PreAuthorize("hasAnyRole('ADMIN','CHARGE_NURSE','BED_MANAGER','ADMISSIONS','OPERATIONS')")
    @GetMapping
    public ResponseEntity<List<DischargePlanResponseDTO>> getAll() {
        return ResponseEntity.ok(service.getAllPlans());
    }

    @PreAuthorize("hasAnyRole('ADMIN','CHARGE_NURSE','BED_MANAGER','ADMISSIONS','OPERATIONS')")
    @GetMapping("/{id}")
    public ResponseEntity<DischargePlanResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getPlanById(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN','CHARGE_NURSE','BED_MANAGER')")
    @PutMapping("/{id}")
    public ResponseEntity<DischargePlanResponseDTO> update(@PathVariable Long id,
                                                           @RequestBody DischargePlanRequestDTO dto) {
        return ResponseEntity.ok(service.   updatePlan(id, dto));
    }

    @PreAuthorize("hasAnyRole('ADMIN','CHARGE_NURSE','BED_MANAGER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deletePlan(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/all")
    public ResponseEntity<Void> deleteAll() {
        service.deleteAllPlans();
        return ResponseEntity.noContent().build();
    }
}
