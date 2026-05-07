package com.bedmaster.module.module_3.DTO;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO returned from triage endpoints.
 */
@Data
@NoArgsConstructor
public class TriageResponse {

    private Long TriageID;
    private String AssessedBy;
    private LocalDateTime AssessedDate;
    private String Notes;
    private Long requestID;

    private Double temperature;
    private Integer heartRate;
    private Integer oxygenSaturation;
    private String bloodPressure;

    public TriageResponse(Long triageID, String assessedBy, LocalDateTime assessedDate,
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
}
