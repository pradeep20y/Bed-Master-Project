package com.bedmaster.module.module_3.entity;

import com.bedmaster.module.module_3.Enum.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity

@Table(name = "admission_request")
public class AdmissionRequest {
    @Id
    @Column(name = "RequestID")
    private Long requestID;
    private Long patientID;

    @OneToMany(mappedBy = "admissionRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TriageNotes> triageNotes;

    private LocalDateTime CreatedDate;

    private String gender;
//--
    private Integer patientAge;
    private String lamaFlag;
//---
    @Enumerated(EnumType.STRING)
    private RequestSpeciality requestSpeciality;

    @Enumerated(EnumType.STRING)
    private Source source;

    @Enumerated(EnumType.STRING)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    private IsolationFlag isolationFlag;

    @Enumerated(EnumType.STRING)
    private Status status;



}
