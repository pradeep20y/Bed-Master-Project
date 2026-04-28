package com.bedmaster.module.module_3.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoutingRequestDTO {

    // Comes directly from AdmissionRequest.gender
    private String patientGender;

    // Comes directly from AdmissionRequest.isolationFlag (as String)
    private String isolationFlag;

    // DERIVED — calculated from isolationFlag using your mapping table
    // None→StandardCare | Contact→PPEKit | Droplet→OxygenSupport
    // Airborne→Ventilator | Bariatric→BariatricBed | Telemetry→CardiacMonitor | Crib→PediatricCrib
    private String deviceFlag;

    // Comes directly from AdmissionRequest.requestSpeciality (as String)
    private String requestedSpeciality;

    private String lamaFlag;
    private Integer patientAge;

}
