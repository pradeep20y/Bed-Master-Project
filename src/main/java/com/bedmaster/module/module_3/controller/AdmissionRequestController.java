package com.bedmaster.module.module_3.controller;

import com.bedmaster.module.module_3.DTO.AdmissionRequest;
import com.bedmaster.module.module_3.DTO.AdmissionResponse;
import com.bedmaster.module.module_3.Service.AdmissionRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admission")
public class AdmissionRequestController {

    @Autowired
    AdmissionRequestService admissionRequestService;

    @PostMapping("/request")
    public ResponseEntity<AdmissionResponse> createAdmissionRequest(
            @RequestBody AdmissionRequest dto) {
        AdmissionResponse response = admissionRequestService.createAdmissionRequest(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/data/{requestID}")
    public ResponseEntity<List<AdmissionResponse>> getAdmissionData(
            @PathVariable Long requestID) {
        return ResponseEntity.ok(admissionRequestService.getAdmissionData(requestID));
    }

    @DeleteMapping("/{requestID}")
    public ResponseEntity<String> deleteAdmission(
            @PathVariable Long requestID) {
        return ResponseEntity.ok(admissionRequestService.deleteAdmission(requestID));
    }

    @PatchMapping("/{requestID}/lama")
    public ResponseEntity<String> updateLamaFlag(
            @PathVariable Long requestID,
            @RequestParam String flag) {
        return ResponseEntity.ok(admissionRequestService.updateLamaFlag(requestID, flag));
    }
}
