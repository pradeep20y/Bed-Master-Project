package com.bedmaster.module.module_3.controller;

import com.bedmaster.module.module_3.DTO.TriageNotesRequest;
import com.bedmaster.module.module_3.DTO.TriageResponse;
import com.bedmaster.module.module_3.Service.TriageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Triage Notes", description = "Endpoints for creating, retrieving, and deleting triage notes attached to admission requests.")
@RequestMapping("/triage")
public class TriageController {

    @Autowired
    TriageService triageService;


    // Creates a triage assessment for an existing admission, capturing vitals and clinical notes.
    // assessedBy and notes are required. Vitals (temperature, heartRate, oxygenSaturation, bloodPressure) are optional. Returns 201.
    @PreAuthorize("hasAnyRole('ADMIN','CHARGE_NURSE','ADMISSIONS')")
    @Operation(summary = "Add triage note", description = "Creates a triage assessment for an existing admission, capturing vitals and clinical notes. The assessedBy and notes fields are required; vitals (temperature, heart rate, oxygen saturation, blood pressure) are optional.")
    @PostMapping("/notes/{requestId}")
    public ResponseEntity<TriageResponse> createTriageNotes(
            @PathVariable Long requestId,
            @RequestBody TriageNotesRequest dto) {
        TriageResponse response = triageService.createTriageNotes(requestId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Returns all triage notes recorded against the given requestID.
    // Returns 404 if the admission does not exist.
    @PreAuthorize("hasAnyRole('ADMIN','CHARGE_NURSE','ADMISSIONS','BED_MANAGER')")
    @Operation(summary = "List triage notes for admission", description = "Returns every triage note recorded against the given requestID. Returns 404 if the admission does not exist.")
    @GetMapping("/notes/{requestID}")
    public ResponseEntity<List<TriageResponse>> getNotes(
            @PathVariable Long requestID) {
        return ResponseEntity.ok(triageService.getNotes(requestID));
    }


    // Deletes a single triage note by its triageID (not requestID).
    // Returns 404 if the triageID does not exist.
    @PreAuthorize("hasAnyRole('ADMIN','CHARGE_NURSE')")
    @Operation(summary = "Delete triage note", description = "Deletes a single triage note identified by its triageID (not requestID). Returns 404 if the triageID does not exist.")
    @DeleteMapping("/notes/{triageID}")
    public ResponseEntity<String> deleteNote(
            @PathVariable Long triageID) {
        return ResponseEntity.ok(triageService.deleteNote(triageID));
    }
}
