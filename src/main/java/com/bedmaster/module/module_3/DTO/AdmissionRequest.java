package com.bedmaster.module.module_3.DTO;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for POST /admission/request.
 * Only contains fields the client is allowed to provide.
 * Server-set fields (requestID, patientID, createdDate, lamaFlag, status) are excluded.
 */
@Data
@NoArgsConstructor
public class AdmissionRequest {

    private String gender;
    private Integer patientAge;
    private String requestSpeciality;   // ICU | MedSurg | StepDown | Peds | OB
    private String source;              // ED | OR | Clinic | TransferIn
    private String priority;            // Emergent | Urgent | Routine
    private String isolationFlag;       // None | Contact | Droplet | AirBorne | Bariatric | Telemetry | Crib
}
