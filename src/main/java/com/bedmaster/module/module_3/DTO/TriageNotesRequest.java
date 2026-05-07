package com.bedmaster.module.module_3.DTO;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for POST /triage/notes/{requestId}.
 * Only contains fields the client provides.
 * Server-set fields (TriageID, AssessedDate, admissionRequest) are excluded.
 */
@Data
@NoArgsConstructor
public class TriageNotesRequest {

    private String assessedBy;
    private String notes;
    private Double temperature;         // e.g. 38.5
    private Integer heartRate;          // bpm, e.g. 102
    private Integer oxygenSaturation;   // %, e.g. 94
    private String bloodPressure;       // "systolic/diastolic", e.g. "140/90"
}
