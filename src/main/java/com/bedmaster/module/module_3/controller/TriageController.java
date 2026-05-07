package com.bedmaster.module.module_3.controller;

import com.bedmaster.module.module_3.DTO.TriageNotesRequest;
import com.bedmaster.module.module_3.DTO.TriageResponse;
import com.bedmaster.module.module_3.Service.TriageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/triage")
public class TriageController {

    @Autowired
    TriageService triageService;

    @PostMapping("/notes/{requestId}")
    public ResponseEntity<TriageResponse> createTriageNotes(
            @PathVariable Long requestId,
            @RequestBody TriageNotesRequest dto) {
        TriageResponse response = triageService.createTriageNotes(requestId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/notes/{requestID}")
    public ResponseEntity<List<TriageResponse>> getNotes(
            @PathVariable Long requestID) {
        return ResponseEntity.ok(triageService.getNotes(requestID));
    }

    @DeleteMapping("/notes/{triageID}")
    public ResponseEntity<String> deleteNote(
            @PathVariable Long triageID) {
        return ResponseEntity.ok(triageService.deleteNote(triageID));
    }
}
