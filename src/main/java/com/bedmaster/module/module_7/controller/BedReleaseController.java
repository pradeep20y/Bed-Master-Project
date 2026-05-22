// Purpose: REST endpoints for the BedRelease ledger. Restricted to ADMIN because the canonical
//          path for creating a release is now the PatientDischargedEvent listener
//          (module_7.listener.PatientDischargedListener) — direct POSTs are an admin override
//          and must not be available to operational roles, otherwise the
//          PatientStay-DISCHARGED ↔ BedRelease invariant could be bypassed.
// Changed: class-level @PreAuthorize("hasRole('ADMIN')") added (matches the convention used by
//          module_1 AdminController). No other behaviour changes.
package com.bedmaster.module.module_7.controller;

import com.bedmaster.module.module_7.dto.BedReleaseRequestDTO;
import com.bedmaster.module.module_7.dto.BedReleaseResponseDTO;
import com.bedmaster.module.module_7.service.BedReleaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Bed Release", description = "Admin-only endpoints exposing the BedRelease ledger. The canonical create path is the PatientDischargedEvent listener; direct POSTs here are an admin override.")
@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/bedrelease")
public class BedReleaseController {

    private final BedReleaseService service;

    public BedReleaseController(BedReleaseService service) {
        this.service = service;
    }

    // This process is auto-triggered.
    @Operation(summary = "Create a bed release (admin override)", description = "Admin-only override to manually insert a BedRelease record. Normally this is triggered by the PatientDischargedEvent listener.")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<BedReleaseResponseDTO> create(@RequestBody BedReleaseRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createRelease(dto));
    }

    @Operation(summary = "List all bed releases", description = "Returns every BedRelease ledger entry recorded for the facility.")
    @GetMapping
    public ResponseEntity<List<BedReleaseResponseDTO>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @Operation(summary = "Get bed release by ID", description = "Retrieves a single BedRelease ledger entry by its unique identifier.")
    @GetMapping("/{id}")
    public ResponseEntity<BedReleaseResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @Operation(summary = "Delete a bed release", description = "Permanently removes a BedRelease ledger entry by ID. Admin-only as it can break the PatientStay-DISCHARGED invariant.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
