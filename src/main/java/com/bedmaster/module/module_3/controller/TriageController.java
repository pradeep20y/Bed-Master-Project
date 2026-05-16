package com.bedmaster.module.module_3.controller;

import com.bedmaster.module.module_3.DTO.TriageNotesRequest;
import com.bedmaster.module.module_3.DTO.TriageResponse;
import com.bedmaster.module.module_3.Service.TriageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/triage")
public class TriageController {

    @Autowired
    TriageService triageService;


    // Creates a triage assessment for an existing admission, capturing vitals and clinical notes.
    // assessedBy and notes are required. Vitals (temperature, heartRate, oxygenSaturation, bloodPressure) are optional. Returns 201.
    @PreAuthorize("hasAnyRole('ADMIN','CHARGE_NURSE','ADMISSIONS')")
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
    @GetMapping("/notes/{requestID}")
    public ResponseEntity<List<TriageResponse>> getNotes(
            @PathVariable Long requestID) {
        return ResponseEntity.ok(triageService.getNotes(requestID));
    }


    // Deletes a single triage note by its triageID (not requestID).
    // Returns 404 if the triageID does not exist.
    @PreAuthorize("hasAnyRole('ADMIN','CHARGE_NURSE')")
    @DeleteMapping("/notes/{triageID}")
    public ResponseEntity<String> deleteNote(
            @PathVariable Long triageID) {
        return ResponseEntity.ok(triageService.deleteNote(triageID));
    }
}
