package com.bedmaster.module.module_3.entity;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor

@Entity

@Table(name = "triage_notes")
public class TriageNotes {
    @Id
    private Long TriageID;

    @JsonProperty("assessedBy")
    private String AssessedBy;
    private LocalDateTime AssessedDate;
    @JsonProperty("notes")
    private String Notes;

    // ── NEW: Vitals fields ───────────────────────────────────────────
    // Captured by nurse during triage assessment
    // All nullable — vitals may not always be recorded at request time
    private Double temperature;        // e.g. 101.8 (°F)
    private Integer heartRate;         // e.g. 135 (bpm)
    private Integer oxygenSaturation;  // e.g. 85 (%)
    private String bloodPressure;      // e.g. "88/55" (stored as string — systolic/diastolic)
    // ────────────────────────────────────────────────────────────────



    @ManyToOne
    @JoinColumn(name = "RequestID", nullable = false)
    private AdmissionRequest admissionRequest;










}
