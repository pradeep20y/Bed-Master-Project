package com.bedmaster.module.module_3.Service.Impl;

import com.bedmaster.module.common.events.IsolationAlertEvent;
import com.bedmaster.module.module_1.annotation.AuditLog;
import com.bedmaster.module.module_1.entity.UserRole;
import com.bedmaster.module.module_3.DTO.AdmissionRequest;
import com.bedmaster.module.module_3.DTO.AdmissionResponse;
import com.bedmaster.module.module_3.Enum.*;
import com.bedmaster.module.module_3.Exceptions.ResourceNotFoundException;
import com.bedmaster.module.module_3.Exceptions.ValidationException;
import com.bedmaster.module.module_3.Repository.AdmissionRequestRepo;
import com.bedmaster.module.module_3.Repository.TriageRepo;
import com.bedmaster.module.module_3.Service.AdmissionRequestService;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdmissionRequestServiceImpl implements AdmissionRequestService {

    @Autowired
    AdmissionRequestRepo admissionRequestRepo;

    @Autowired
    TriageRepo triageRepo;

    @Autowired
    ApplicationEventPublisher eventPublisher;

    private long requestCounter;
    private long patientCounter;

    @PostConstruct
    private void initCounters() {
        requestCounter = admissionRequestRepo.findMaxRequestId() + 1;
        patientCounter = admissionRequestRepo.findMaxPatientId() + 1;
    }

    @Override
    @AuditLog(action = "CREATE_ADMISSION")
    public AdmissionResponse createAdmissionRequest(AdmissionRequest dto) {

        // Use fully qualified entity name to avoid ambiguity with the DTO class name
        com.bedmaster.module.module_3.entity.AdmissionRequest entity =
                new com.bedmaster.module.module_3.entity.AdmissionRequest();

        entity.setGender(dto.getGender());
        entity.setPatientAge(dto.getPatientAge());

        entity.setRequestSpeciality(dto.getRequestSpeciality() != null
                ? RequestSpeciality.valueOf(dto.getRequestSpeciality()) : null);
        entity.setSource(dto.getSource() != null
                ? Source.valueOf(dto.getSource()) : Source.Clinic);
        entity.setPriority(dto.getPriority() != null
                ? Priority.valueOf(dto.getPriority()) : Priority.Routine);
        entity.setIsolationFlag(dto.getIsolationFlag() != null
                ? IsolationFlag.valueOf(dto.getIsolationFlag()) : IsolationFlag.None);

        // Server-set fields — client is not allowed to supply these
        entity.setStatus(Status.Open);
        entity.setLamaFlag("None");
        entity.setCreatedDate(LocalDateTime.now());
        entity.setPatientID(patientCounter++);
        entity.setRequestID(requestCounter++);

        admissionRequestRepo.save(entity);

        if (entity.getIsolationFlag() != null && entity.getIsolationFlag() != IsolationFlag.None) {
            eventPublisher.publishEvent(new IsolationAlertEvent(
                this,
                entity.getRequestID(),
                entity.getPatientID(),
                entity.getIsolationFlag().name(),
                List.of(UserRole.ROLE_BED_MANAGER, UserRole.ROLE_CHARGE_NURSE)
            ));
        }

        return toDTO(entity);
    }

    @Override
    public List<AdmissionResponse> getAllAdmissions() {
        return admissionRequestRepo.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    public List<AdmissionResponse> getAdmissionData(Long requestID) {
        com.bedmaster.module.module_3.entity.AdmissionRequest d =
                admissionRequestRepo.findById(requestID)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Admission Request not found for ID: " + requestID));
        return List.of(toDTO(d));
    }

    @Override
    @AuditLog(action = "DELETE_ADMISSION")
    @Transactional
    public String deleteAdmission(Long requestID) {
        com.bedmaster.module.module_3.entity.AdmissionRequest entity =
                admissionRequestRepo.findById(requestID)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Admission Request not found for ID: " + requestID));
        triageRepo.deleteByAdmissionRequest_RequestID(requestID);
        admissionRequestRepo.delete(entity);
        return "Deletion Success";
    }

    @Override
    @AuditLog(action = "UPDATE_LAMA_FLAG")
    public String updateLamaFlag(Long requestID, String lamaFlag) {
        if (!lamaFlag.equals("LAMA") && !lamaFlag.equals("None"))
            throw new ValidationException(
                    "Invalid lamaFlag value: '" + lamaFlag + "'. Allowed: 'LAMA' or 'None'");

        com.bedmaster.module.module_3.entity.AdmissionRequest entity =
                admissionRequestRepo.findById(requestID)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Admission Request not found for ID: " + requestID));

        entity.setLamaFlag(lamaFlag);
        admissionRequestRepo.save(entity);
        return "LAMA flag updated to: " + lamaFlag;
    }

    @Override
    @AuditLog(action = "UPDATE_ADMISSION_STATUS")
    public AdmissionResponse updateStatus(Long requestID, String status) {
        com.bedmaster.module.module_3.entity.AdmissionRequest entity =
                admissionRequestRepo.findById(requestID)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Admission Request not found for ID: " + requestID));
        entity.setStatus(Status.valueOf(status));
        admissionRequestRepo.save(entity);
        return toDTO(entity);
    }

    // ── Mapping helper ────────────────────────────────────────────────────────
    private AdmissionResponse toDTO(com.bedmaster.module.module_3.entity.AdmissionRequest d) {
        return new AdmissionResponse(
                d.getRequestID(),
                d.getPatientID(),
                d.getCreatedDate(),
                d.getGender(),
                d.getPatientAge(),
                d.getLamaFlag(),
                d.getRequestSpeciality(),
                d.getSource(),
                d.getPriority(),
                d.getIsolationFlag(),
                d.getStatus()
        );
    }
}
