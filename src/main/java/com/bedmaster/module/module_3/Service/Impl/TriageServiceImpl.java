package com.bedmaster.module.module_3.Service.Impl;

import com.bedmaster.module.module_1.annotation.AuditLog;
import com.bedmaster.module.module_3.DTO.TriageNotesRequest;
import com.bedmaster.module.module_3.DTO.TriageResponse;
import com.bedmaster.module.module_3.Exceptions.ResourceNotFoundException;
import com.bedmaster.module.module_3.Exceptions.ValidationException;
import com.bedmaster.module.module_3.Repository.AdmissionRequestRepo;
import com.bedmaster.module.module_3.Repository.TriageRepo;
import com.bedmaster.module.module_3.Service.TriageService;
import com.bedmaster.module.module_3.entity.AdmissionRequest;
import com.bedmaster.module.module_3.entity.TriageNotes;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TriageServiceImpl implements TriageService {

    @Autowired
    TriageRepo triageRepo;

    @Autowired
    AdmissionRequestRepo admissionRequestRepo;

    private long triageCounter;

    @PostConstruct
    private void initCounters() {
        triageCounter = triageRepo.findMaxTriageId() + 1;
    }

    @Override
    @AuditLog(action = "CREATE_TRIAGE_NOTE")
    public TriageResponse createTriageNotes(Long requestId, TriageNotesRequest dto) {

        if (dto.getNotes() == null || dto.getNotes().isBlank())
            throw new ValidationException("Triage notes content cannot be empty");
        if (dto.getAssessedBy() == null || dto.getAssessedBy().isBlank())
            throw new ValidationException("AssessedBy cannot be empty");

        AdmissionRequest admissionRequest = admissionRequestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Admission Request not found for ID: " + requestId));

        TriageNotes entity = new TriageNotes();
        entity.setTriageID(triageCounter++);
        entity.setAssessedBy(dto.getAssessedBy());
        entity.setNotes(dto.getNotes());
        entity.setAssessedDate(LocalDateTime.now());
        entity.setTemperature(dto.getTemperature());
        entity.setHeartRate(dto.getHeartRate());
        entity.setOxygenSaturation(dto.getOxygenSaturation());
        entity.setBloodPressure(dto.getBloodPressure());
        entity.setAdmissionRequest(admissionRequest);

        triageRepo.save(entity);

        return toDTO(entity);
    }

    @Override
    public List<TriageResponse> getNotes(Long requestID) {
        if (!admissionRequestRepo.existsById(requestID))
            throw new ResourceNotFoundException(
                    "Admission Request not found for ID: " + requestID);

        return triageRepo.findByAdmissionRequest_RequestID(requestID)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    @AuditLog(action = "DELETE_TRIAGE_NOTE")
    @Transactional
    public String deleteNote(Long triageID) {
        if (!triageRepo.existsById(triageID))
            throw new ResourceNotFoundException(
                    "Triage Note not found for ID: " + triageID);
        triageRepo.deleteById(triageID);
        return "Deletion Success";
    }

    // ── Mapping helper ────────────────────────────────────────────────────────
    private TriageResponse toDTO(TriageNotes n) {
        return new TriageResponse(
                n.getTriageID(),
                n.getAssessedBy(),
                n.getAssessedDate(),
                n.getNotes(),
                n.getAdmissionRequest().getRequestID(),
                n.getTemperature(),
                n.getHeartRate(),
                n.getOxygenSaturation(),
                n.getBloodPressure()
        );
    }
}
