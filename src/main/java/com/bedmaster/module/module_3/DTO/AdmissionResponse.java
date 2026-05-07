package com.bedmaster.module.module_3.DTO;

import com.bedmaster.module.module_3.Enum.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO returned from admission endpoints.
 */
@Data
@NoArgsConstructor
public class AdmissionResponse {

    private Long requestID;
    private Long patientID;
    private LocalDateTime CreatedDate;
    private String gender;
    private RequestSpeciality requestSpeciality;
    private Source source;
    private Priority priority;
    private IsolationFlag isolationFlag;
    private Status status;
    private Integer patientAge;
    private String lamaFlag;

    public AdmissionResponse(Long requestID, Long patientID, LocalDateTime createdDate,
                             String gender, Integer patientAge, String lamaFlag,
                             RequestSpeciality requestSpeciality, Source source,
                             Priority priority, IsolationFlag isolationFlag, Status status) {
        this.requestID = requestID;
        this.patientID = patientID;
        this.CreatedDate = createdDate;
        this.gender = gender;
        this.patientAge = patientAge;
        this.lamaFlag = lamaFlag;
        this.requestSpeciality = requestSpeciality;
        this.source = source;
        this.priority = priority;
        this.isolationFlag = isolationFlag;
        this.status = status;
    }
}
