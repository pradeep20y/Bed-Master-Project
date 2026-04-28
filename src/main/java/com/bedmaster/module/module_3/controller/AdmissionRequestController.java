package com.bedmaster.module.module_3.controller;


import com.bedmaster.module.module_3.DTO.AdmissionDTO;
import com.bedmaster.module.module_3.Service.Impl.AdmissionRequestServiceImpl;
import com.bedmaster.module.module_3.entity.AdmissionRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class AdmissionRequestController {

    @Autowired
    AdmissionRequestServiceImpl admissionRequestServiceImpl;

    // Creating admission request
    @PostMapping("admission/request")
    public ResponseEntity<String> createAdmissionRequest(@RequestBody AdmissionRequest admissionRequest){
        admissionRequestServiceImpl.createAdmissionRequest(admissionRequest);
        return ResponseEntity.ok( "Admission request created successfully");
    }

    @GetMapping("/getAdmissionData/{requestID}")
    public List<AdmissionDTO> getAdmissionData(@PathVariable Long requestID){
        return admissionRequestServiceImpl.getAdmissionData(requestID);
    }

    @DeleteMapping("/deleteAdmission/{requestID}")
    public String deleteAdmission(@PathVariable Long requestID){
        return admissionRequestServiceImpl.deleteAdmission(requestID);

    }

    // ── — update lamaFlag only ───────────────────────────
    // Example : PATCH /admission/10000/lama?flag=LAMA
    // To reset:     PATCH /admission/10000/lama?flag=None
    @PatchMapping("/admission/{requestID}/lama")
    public ResponseEntity<String> updateLamaFlag(
            @PathVariable Long requestID,
            @RequestParam String flag) {

        String result = admissionRequestServiceImpl.updateLamaFlag(requestID, flag);
        return ResponseEntity.ok(result);
    }

}
