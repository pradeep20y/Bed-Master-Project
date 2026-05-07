package com.bedmaster.module.module_3.Service;

import com.bedmaster.module.module_2.service.BedService;

import com.bedmaster.module.module_3.DTO.RoutingPayloadResponse;
import com.bedmaster.module.module_3.Enum.IsolationFlag;
import com.bedmaster.module.module_3.Exceptions.ResourceNotFoundException;
import com.bedmaster.module.module_3.Repository.AdmissionRequestRepo;
import com.bedmaster.module.module_3.entity.AdmissionRequest;

import com.bedmaster.module.module_5.dto.BedCandidateRequest;
import com.bedmaster.module.module_5.dto.FindSafeBedsResponse;
import com.bedmaster.module.module_5.dto.RoutingRequest;
import com.bedmaster.module.module_5.enums.DeviceFlag;
import com.bedmaster.module.module_5.enums.LamaFlag;
import com.bedmaster.module.module_5.enums.RoomPolicy;
import com.bedmaster.module.module_5.enums.UnitType;
import com.bedmaster.module.module_5.service.RoutingService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoutingPayloadService {

    @Autowired
    AdmissionRequestRepo admissionRequestRepo;

    @Autowired
    private RoutingService routingService;

    @Autowired
    private BedService bedService;

    // ── Builds routing payload DTO for GET /admission/{requestId}/routing-payload ──
    public RoutingPayloadResponse buildRoutingPayload(Long requestId) {
        AdmissionRequest request = admissionRequestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Admission Request not found for ID: " + requestId));

        String deviceFlag = deriveDeviceFlag(request.getIsolationFlag());

        return new RoutingPayloadResponse(
                request.getGender(),
                normalizeIsolationFlag(request.getIsolationFlag()),
                deviceFlag,
                request.getRequestSpeciality() != null
                        ? request.getRequestSpeciality().name() : null,
                request.getLamaFlag() != null ? request.getLamaFlag() : "None",
                request.getPatientAge()
        );
    }

    // ── Integration method — fetches beds from module_2, calls module_5 routing engine ──
    public FindSafeBedsResponse findSafeBedsForRequest(Long requestId) {

        AdmissionRequest request = admissionRequestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Admission Request not found for ID: " + requestId));

        List<BedCandidateRequest> availableBeds = bedService
                .getAvailableBedsForRouting()
                .stream()
                .map(b -> {
                    BedCandidateRequest dto = new BedCandidateRequest();
                    dto.setBedId(b.getBedId().longValue());
                    dto.setAttributes(b.getAttributes());
                    dto.setCurrentRoomPolicy(
                            RoomPolicy.valueOf(b.getCurrentRoomPolicy().toUpperCase())
                    );
                    dto.setUnitType(
                            UnitType.valueOf(b.getUnitType().toUpperCase())
                    );
                    return dto;
                })
                .toList();

        RoutingRequest routingRequest = new RoutingRequest();
        routingRequest.setPatientGender(request.getGender());
        routingRequest.setIsolationFlag(
                mapToModule5IsolationFlag(request.getIsolationFlag()));
        routingRequest.setDeviceFlag(
                DeviceFlag.valueOf(
                        deriveDeviceFlag(request.getIsolationFlag()).toUpperCase()));
        routingRequest.setLamaFlag(
                LamaFlag.valueOf(
                        (request.getLamaFlag() != null ? request.getLamaFlag() : "NONE").toUpperCase()));
        routingRequest.setPatientAge(request.getPatientAge());
        routingRequest.setRequestedSpeciality(
                request.getRequestSpeciality() != null
                        ? request.getRequestSpeciality().name() : null);
        routingRequest.setAvailableBeds(availableBeds);

        return routingService.findSafeBeds(routingRequest);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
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
}
