package com.bedmaster.module.module_3.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for GET /admission/{requestId}/routing-payload.
 * Represents the routing payload built from an AdmissionRequest for consumption by the routing engine.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoutingPayloadResponse {

    // From AdmissionRequest.gender
    private String patientGender;

    // From AdmissionRequest.isolationFlag (as String)
    private String isolationFlag;

    // Derived from isolationFlag
    private String deviceFlag;

    // From AdmissionRequest.requestSpeciality (as String)
    private String requestedSpeciality;

    private String lamaFlag;
    private Integer patientAge;
}
