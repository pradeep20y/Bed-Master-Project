package com.bedmaster.module.module_5.dto;

import com.bedmaster.module.module_5.enums.DeviceFlag;
import com.bedmaster.module.module_5.enums.IsolationFlag;
import com.bedmaster.module.module_5.enums.LamaFlag;
import lombok.Data;

import java.util.List;

/**
 * Request body for POST /api/v1/routing/find-safe-beds.
 * Contains patient profile and the list of candidate beds to evaluate.
 */
@Data
public class RoutingRequest {

    private String patientGender;
    private IsolationFlag isolationFlag;          // AIRBORNE / DROPLET / CONTACT / NONE
    private DeviceFlag deviceFlag;                // BARIATRIC / TELEMETRY / CRIB / VENTILATOR / NONE
    private LamaFlag lamaFlag;                    // LAMA / NONE
    private Integer patientAge;
    private String requestedSpeciality;
    private List<BedCandidateRequest> availableBeds;
}
