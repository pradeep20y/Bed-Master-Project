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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/bedrelease")
public class BedReleaseController {

    private final BedReleaseService service;

    public BedReleaseController(BedReleaseService service) {
        this.service = service;
    }

    // This process is auto-triggered.
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<BedReleaseResponseDTO> create(@RequestBody BedReleaseRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createRelease(dto));
    }

    @GetMapping
    public ResponseEntity<List<BedReleaseResponseDTO>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BedReleaseResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
