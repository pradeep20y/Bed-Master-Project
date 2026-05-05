package com.bedmaster.module.module_3.Service;
import com.bedmaster.module.module_1.entity.request;
import com.bedmaster.module.module_2.inventory.service.BedService;


import com.bedmaster.module.module_3.DTO.RoutingRequestDTO;
import com.bedmaster.module.module_3.Enum.IsolationFlag;
import com.bedmaster.module.module_3.Exceptions.ResourceNotFoundException;
import com.bedmaster.module.module_3.Repository.AdmissionRequestRepo;
import com.bedmaster.module.module_3.entity.AdmissionRequest;

// ── NEW imports for integration ───────────────────────────────
import com.bedmaster.module.module_5.dto.BedCandidateDTO;
import com.bedmaster.module.module_5.enums.DeviceFlag;
import com.bedmaster.module.module_5.enums.LamaFlag;
import com.bedmaster.module.module_5.enums.RoomPolicy;
import com.bedmaster.module.module_5.enums.UnitType;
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


    @Autowired
    private BedService bedService;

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
    public Map<String, Object> findSafeBedsForRequest(Long requestId) {

        // Step 1 — fetch admission request
        AdmissionRequest request = admissionRequestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Admission Request not found for ID: " + requestId));

        // Step 2 — get available beds from module_2 automatically
        List<BedCandidateDTO> availableBeds = bedService
                .getAvailableBedsForRouting()
                .stream()
                .map(b -> {
                    BedCandidateDTO dto = new BedCandidateDTO();
                    dto.setBedId(b.getBedId().longValue());
                    dto.setAttributes(b.getAttributes());
                    dto.setCurrentRoomPolicy(
                            RoomPolicy.valueOf(b.getCurrentRoomPolicy().toUpperCase())
                    );
                    dto.setUnitType(
                            UnitType.valueOf(b.getUnitType().toUpperCase())
                    );                    return dto;
                })
                .toList();

        // Step 3 — build routing request
        com.bedmaster.module.module_5.dto.RoutingRequestDTO routingRequest =
                new com.bedmaster.module.module_5.dto.RoutingRequestDTO();
        routingRequest.setPatientGender(request.getGender());
        routingRequest.setIsolationFlag(
                mapToModule5IsolationFlag(request.getIsolationFlag()));
        routingRequest.setDeviceFlag(
                DeviceFlag.valueOf(
                        deriveDeviceFlag(request.getIsolationFlag()).toUpperCase()));
        routingRequest.setLamaFlag(
                LamaFlag.valueOf(
                        (request.getLamaFlag() != null ? request.getLamaFlag() : "NONE").toUpperCase()));        routingRequest.setPatientAge(request.getPatientAge());
        routingRequest.setRequestedSpeciality(
                request.getRequestSpeciality() != null
                        ? request.getRequestSpeciality().name() : null);
        routingRequest.setAvailableBeds(availableBeds);

        // Step 4 — call routing engine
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


    private com.bedmaster.module.module_5.enums.IsolationFlag mapToModule5IsolationFlag(
            IsolationFlag flag) {
        if (flag == null) return com.bedmaster.module.module_5.enums.IsolationFlag.NONE;
        return switch (flag) {
            case AirBorne  -> com.bedmaster.module.module_5.enums.IsolationFlag.AIRBORNE;
            case Droplet   -> com.bedmaster.module.module_5.enums.IsolationFlag.DROPLET;
            case Contact   -> com.bedmaster.module.module_5.enums.IsolationFlag.CONTACT;
            default        -> com.bedmaster.module.module_5.enums.IsolationFlag.NONE;
        };
    }

    private com.bedmaster.module.module_5.enums.DeviceFlag mapToModule5DeviceFlag(
            IsolationFlag flag) {
        if (flag == null) return com.bedmaster.module.module_5.enums.DeviceFlag.NONE;
        return switch (flag) {
            case Bariatric -> com.bedmaster.module.module_5.enums.DeviceFlag.BARIATRIC;
            case Telemetry -> com.bedmaster.module.module_5.enums.DeviceFlag.TELEMETRY;
            case Crib      -> com.bedmaster.module.module_5.enums.DeviceFlag.CRIB;
            default        -> com.bedmaster.module.module_5.enums.DeviceFlag.NONE;
        };
    }
}