package com.bedmaster.module.module_3.DTO;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class TriageDTO {
    private Long TriageID;
    private String AssessedBy;
    private LocalDateTime AssessedDate;
    private String Notes;
    private Long requestID;

    // ── NEW: Vitals fields ───────────────────────────────────────────
    private Double temperature;
    private Integer heartRate;
    private Integer oxygenSaturation;
    private String bloodPressure;
    // ────────────────────────────────────────────────────────────────

    // UPDATE: Expand the existing constructor to include vitals
    public TriageDTO(Long triageID, String assessedBy, LocalDateTime assessedDate,
                     String notes, Long requestID,
                     Double temperature, Integer heartRate,
                     Integer oxygenSaturation, String bloodPressure) {
        this.TriageID = triageID;
        this.AssessedBy = assessedBy;
        this.AssessedDate = assessedDate;
        this.Notes = notes;
        this.requestID = requestID;
        this.temperature = temperature;
        this.heartRate = heartRate;
        this.oxygenSaturation = oxygenSaturation;
        this.bloodPressure = bloodPressure;
    }

//    public TriageDTO(Long triageID, String assessedBy, LocalDateTime assessedDate, String notes, Long requestID){
//        this.TriageID=triageID;
//        this.AssessedBy=assessedBy;
//        this.AssessedDate=assessedDate;
//        this.Notes=notes;
//        this.requestID=requestID;
//    }



}
