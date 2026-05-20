package com.bedmaster.module.module_3.controller;

import com.bedmaster.module.module_3.DTO.AdmissionRequest;
import com.bedmaster.module.module_3.DTO.AdmissionResponse;
import com.bedmaster.module.module_3.Service.AdmissionRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admission")
public class AdmissionRequestController {

    @Autowired
    AdmissionRequestService admissionRequestService;


    // Creates a new admission request with patient details (gender, age, speciality, source, priority, isolationFlag).
    // Server auto-sets requestID, patientID, status (Open), lamaFlag (None), and createdDate. Returns 201 with full AdmissionResponse.
    @PreAuthorize("hasAnyRole('ADMIN','ADMISSIONS','CHARGE_NURSE')")
    @PostMapping("/request")
    public ResponseEntity<AdmissionResponse> createAdmissionRequest(
            @RequestBody AdmissionRequest dto) {
        AdmissionResponse response = admissionRequestService.createAdmissionRequest(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Returns all admission requests in the system.
    @PreAuthorize("hasAnyRole('ADMIN','ADMISSIONS','BED_MANAGER','CHARGE_NURSE')")
    @GetMapping("/all")
    public ResponseEntity<List<AdmissionResponse>> getAllAdmissions() {
        return ResponseEntity.ok(admissionRequestService.getAllAdmissions());
    }

    // Fetches all admission records matching the given requestID.
    // Returns 404 if no admission exists for the provided ID.
    @PreAuthorize("hasAnyRole('ADMIN','ADMISSIONS','BED_MANAGER','CHARGE_NURSE')")
    @GetMapping("/data/{requestID}")
    public ResponseEntity<List<AdmissionResponse>> getAdmissionData(
            @PathVariable Long requestID) {
        return ResponseEntity.ok(admissionRequestService.getAdmissionData(requestID));
    }

    // Deletes the admission record and all its associated triage notes (cascade delete).
    // Returns 404 if the requestID does not exist.
    @PreAuthorize("hasAnyRole('ADMIN','ADMISSIONS')")
    @DeleteMapping("/{requestID}")
    public ResponseEntity<String> deleteAdmission(
            @PathVariable Long requestID) {
        return ResponseEntity.ok(admissionRequestService.deleteAdmission(requestID));
    }

    // Updates only the LAMA (Left Against Medical Advice) flag for a given admission.
    // Accepted values for flag param: "LAMA" or "None". Returns 404 if admission not found.
    @PreAuthorize("hasAnyRole('ADMIN','ADMISSIONS','CHARGE_NURSE')")
    @PatchMapping("/{requestID}/lama")
    public ResponseEntity<String> updateLamaFlag(
            @PathVariable Long requestID,
            @RequestParam String flag) {
        return ResponseEntity.ok(admissionRequestService.updateLamaFlag(requestID, flag));
    }

    // Updates the status of an admission request.
    // Accepted values: Open, Matched, Admitted, Cancelled
    @PreAuthorize("hasAnyRole('ADMIN','ADMISSIONS','BED_MANAGER','CHARGE_NURSE')")
    @PatchMapping("/{requestID}/status")
    public ResponseEntity<AdmissionResponse> updateStatus(
            @PathVariable Long requestID,
            @RequestParam String status) {
        return ResponseEntity.ok(admissionRequestService.updateStatus(requestID, status));
    }
}
