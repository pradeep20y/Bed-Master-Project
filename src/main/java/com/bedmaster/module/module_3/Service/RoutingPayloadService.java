package com.bedmaster.module.module_3.Service;

import com.bedmaster.module.module_3.DTO.RoutingRequestDTO;
import com.bedmaster.module.module_3.Enum.IsolationFlag;
import com.bedmaster.module.module_3.Exceptions.ResourceNotFoundException;
import com.bedmaster.module.module_3.Repository.AdmissionRequestRepo;
import com.bedmaster.module.module_3.entity.AdmissionRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RoutingPayloadService {
    @Autowired
    AdmissionRequestRepo admissionRequestRepo;

    // ── Main method: called by the controller ────────────────────────────────
    // Fetches the admission, derives deviceFlag, returns clean DTO for Lavanya
    public RoutingRequestDTO buildRoutingPayload(Long requestId) {

        AdmissionRequest request = admissionRequestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Admission Request not found for ID: " + requestId));

        String deviceFlag = deriveDeviceFlag(request.getIsolationFlag());

        return new RoutingRequestDTO(
                request.getGender(),                                      // patientGender
                normalizeIsolationFlag(request.getIsolationFlag()),        // isolationFlag
                deviceFlag,                                                // deviceFlag
                request.getRequestSpeciality() != null
                        ? request.getRequestSpeciality().name() : null,    // requestedSpeciality

                request.getLamaFlag() != null
                        ? request.getLamaFlag() : "None",                  // lamaFlag — fallback to "None"
                request.getPatientAge()                                    // patientAge — nullable, pass as-is

        );
    }

    // ── Private helper: your isolation → device mapping table ───────────────
    // Each IsolationFlag value maps to exactly one required device
    // This lives here — pure logic, no DB call needed
    private String deriveDeviceFlag(IsolationFlag isolationFlag) {

        if (isolationFlag == null) return "StandardCare";

        return switch (isolationFlag) {
            case None      -> "StandardCare";   // routine monitoring, no special device
            case Contact   -> "PPEKit";          // staff need gloves/gowns
            case Droplet   -> "OxygenSupport";   // nasal cannula or mask
            case AirBorne  -> "Ventilator";      // advanced respiratory support
            case Bariatric -> "BariatricBed";    // reinforced bariatric bed
            case Telemetry -> "CardiacMonitor";  // continuous ECG monitoring
            case Crib      -> "PediatricCrib";   // for infants/young children
        };
    }



    private String normalizeIsolationFlag(IsolationFlag isolationFlag) {
        if (isolationFlag == null) return "None";
        return switch (isolationFlag) {
            case None      -> "None";
            case Contact   -> "Contact";
            case Droplet   -> "Droplet";
            case AirBorne  -> "Airborne";   // fix casing from enum name
            case Bariatric -> "Bariatric";
            case Telemetry -> "Telemetry";
            case Crib      -> "Crib";
        };
    }
}
