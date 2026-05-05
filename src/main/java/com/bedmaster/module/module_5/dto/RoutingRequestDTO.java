package com.bedmaster.module.module_5.dto;

import com.bedmaster.module.module_5.enums.DeviceFlag;
import com.bedmaster.module.module_5.enums.IsolationFlag;
import com.bedmaster.module.module_5.enums.LamaFlag;
import lombok.Data;
import java.util.List;

@Data
public class RoutingRequestDTO {
    private String patientGender;
    private IsolationFlag isolationFlag;       // AIRBORNE / DROPLET / CONTACT / NONE
    private DeviceFlag deviceFlag;             // BARIATRIC / TELEMETRY / CRIB / VENTILATOR / NONE
    private LamaFlag lamaFlag;                 // LAMA / NONE
    private Integer patientAge;
    private String requestedSpeciality;
    private List<BedCandidateDTO> availableBeds;
}