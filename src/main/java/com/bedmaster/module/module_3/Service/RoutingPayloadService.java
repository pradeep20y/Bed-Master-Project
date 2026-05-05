package com.bedmaster.module.module_3.Service;

import com.bedmaster.module.module_3.DTO.RoutingRequestDTO;
import com.bedmaster.module.module_3.Enum.IsolationFlag;
import com.bedmaster.module.module_3.Exceptions.ResourceNotFoundException;
import com.bedmaster.module.module_3.Repository.AdmissionRequestRepo;
import com.bedmaster.module.module_3.entity.AdmissionRequest;

// ── NEW imports for integration ───────────────────────────────
import com.bedmaster.module.module_5.dto.BedCandidateDTO;
import com.bedmaster.module.module_5.service.RoutingService;
// ─────────────────────────────────────────────────────────────

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class RoutingPayloadService {

    @Autowired
    AdmissionRequestRepo admissionRequestRepo;

    // ── NEW: inject Lavanya's RoutingService directly ─────────────────
    @Autowired
    private RoutingService routingService;
    // ──────────────────────────────────────────────────────────────────

    // ── EXISTING: builds routing payload for Lavanya ──────────────────
    public RoutingRequestDTO buildRoutingPayload(Long requestId) {
        AdmissionRequest request = admissionRequestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Admission Request not found for ID: " + requestId));

        String deviceFlag = deriveDeviceFlag(request.getIsolationFlag());

        return new RoutingRequestDTO(
                request.getGender(),
                normalizeIsolationFlag(request.getIsolationFlag()),
                deviceFlag,
                request.getRequestSpeciality() != null
                        ? request.getRequestSpeciality().name() : null,
                request.getLamaFlag() != null ? request.getLamaFlag() : "None",
                request.getPatientAge()
        );
    }

    // ── NEW: integration method — combines your patient data + her bed list
    //         then calls her routing engine directly (no HTTP needed)     ──
    public Map<String, Object> findSafeBedsForRequest(
            Long requestId,
            List<BedCandidateDTO> availableBeds) {

        // Step 1 — fetch your admission
        AdmissionRequest request = admissionRequestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Admission Request not found for ID: " + requestId));

        // Step 2 — build Lavanya's RoutingRequestDTO using your patient data
        com.bedmaster.module.module_5.dto.RoutingRequestDTO routingRequest =
                new com.bedmaster.module.module_5.dto.RoutingRequestDTO();

        routingRequest.setPatientGender(request.getGender());
        routingRequest.setIsolationFlag(normalizeIsolationFlag(request.getIsolationFlag()));
        routingRequest.setDeviceFlag(deriveDeviceFlag(request.getIsolationFlag()));
        routingRequest.setLamaFlag(request.getLamaFlag() != null ? request.getLamaFlag() : "None");
        routingRequest.setPatientAge(request.getPatientAge());
        routingRequest.setRequestedSpeciality(
                request.getRequestSpeciality() != null
                        ? request.getRequestSpeciality().name() : null);
        routingRequest.setAvailableBeds(availableBeds);

        // Step 3 — call Lavanya's service directly — pure Java method call
        return routingService.findSafeBeds(routingRequest);
    }
    // ──────────────────────────────────────────────────────────────────

    // ── EXISTING helpers ──────────────────────────────────────────────
    private String deriveDeviceFlag(IsolationFlag isolationFlag) {
        if (isolationFlag == null) return "None";
        return switch (isolationFlag) {
            case None      -> "None";
            case Contact   -> "None";
            case Droplet   -> "None";
            case AirBorne  -> "None";
            case Bariatric -> "Bariatric";
            case Telemetry -> "Telemetry";
            case Crib      -> "Crib";
        };
    }

    private String normalizeIsolationFlag(IsolationFlag isolationFlag) {
        if (isolationFlag == null) return "None";
        return switch (isolationFlag) {
            case None      -> "None";
            case Contact   -> "Contact";
            case Droplet   -> "Droplet";
            case AirBorne  -> "Airborne";
            case Bariatric -> "Bariatric";
            case Telemetry -> "Telemetry";
            case Crib      -> "Crib";
        };
    }
}