package com.bedmaster.module.module_3.Service.Impl;
import com.bedmaster.module.module_3.DTO.AdmissionDTO;
import com.bedmaster.module.module_3.Enum.*;

import com.bedmaster.module.module_3.Exceptions.ResourceNotFoundException;
import com.bedmaster.module.module_3.Exceptions.ValidationException;
import com.bedmaster.module.module_3.Repository.AdmissionRequestRepo;
import com.bedmaster.module.module_3.Repository.TriageRepo;
import com.bedmaster.module.module_3.Service.AdmissionRequestService;
import com.bedmaster.module.module_3.entity.AdmissionRequest;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Service
public class AdmissionRequestServiceImpl implements AdmissionRequestService {

    @Autowired
    AdmissionRequestRepo admissionRequestRepo;
    @Autowired
    TriageRepo triageRepo;

    //Logic for creating admission request
    private long requestCounter;
    private long patientCounter;

    @PostConstruct
    private void initCounters(){
        requestCounter=admissionRequestRepo.findMaxRequestId()+1;
        patientCounter=admissionRequestRepo.findMaxPatientId()+1;
    }

    public void createAdmissionRequest(AdmissionRequest admissionRequest) {

        if (admissionRequest.getStatus() == null)
            admissionRequest.setStatus(Status.Open);
        if (admissionRequest.getSource() == null)
            admissionRequest.setSource(Source.Clinic);
        if (admissionRequest.getPriority() == null)
            admissionRequest.setPriority(Priority.Routine);
        if (admissionRequest.getIsolationFlag() == null)
            admissionRequest.setIsolationFlag(IsolationFlag.None);

        // ── NEW: default lamaFlag to "None" on every new admission ──
        admissionRequest.setLamaFlag("None");
        // ─────────────────────────────────────────────────────────────

        admissionRequest.setCreatedDate(LocalDateTime.now());
        admissionRequest.setPatientID(patientCounter++);
        admissionRequest.setRequestID(requestCounter++);

        admissionRequestRepo.save(admissionRequest);
    }



    public List<AdmissionDTO> getAdmissionData(Long requestID) {
        AdmissionRequest d = admissionRequestRepo.findById(requestID)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Admission Request not found for ID: " + requestID));

        return List.of(new AdmissionDTO(
                d.getRequestID(),
                d.getPatientID(),
                d.getCreatedDate(),
                d.getGender(),
                d.getPatientAge(),          // ── NEW (position 5)
                d.getLamaFlag(),            // ── NEW (position 6)
                d.getRequestSpeciality(),   // position 7
                d.getSource(),              // position 8
                d.getPriority(),            // position 9
                d.getIsolationFlag(),       // position 10
                d.getStatus()               // position 11
        ));
    }

    @Transactional
    public String deleteAdmission(Long requestID) {

            // delete all triage notes linked to this admission
            AdmissionRequest admissionRequest = admissionRequestRepo.findById(requestID)
                    .orElseThrow(() -> new ResourceNotFoundException("Admission Request not found"));

            triageRepo.deleteByAdmissionRequest_RequestID(requestID);
            admissionRequestRepo.delete(admissionRequest);
            return "Deletion Success";

    }

    // ── NEW: PATCH — only updates lamaFlag, nothing else ────────────
    public String updateLamaFlag(Long requestID, String lamaFlag) {

        // Validate — only "LAMA" or "None" are valid values
        if (!lamaFlag.equals("LAMA") && !lamaFlag.equals("None"))
            throw new ValidationException(
                    "Invalid lamaFlag value: '" + lamaFlag + "'. Allowed: 'LAMA' or 'None'");

        AdmissionRequest admissionRequest = admissionRequestRepo.findById(requestID)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Admission Request not found for ID: " + requestID));

        admissionRequest.setLamaFlag(lamaFlag);
        admissionRequestRepo.save(admissionRequest);
        return "LAMA flag updated to: " + lamaFlag;
    }


}

