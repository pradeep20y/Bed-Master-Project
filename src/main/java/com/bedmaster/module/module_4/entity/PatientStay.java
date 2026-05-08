// Purpose: JPA entity tracking a patient's hospital stay (admission, current bed/unit, status).
// Changed: package moved from com.bedmaster.bed_service.entity to com.bedmaster.module.module_4.entity;
//          field names normalized to lower-camelCase to match project convention
//          (StayID -> stayID, PatientID -> patientID, AdmissionDate -> admissionDate,
//           CurrentUnitID -> currentUnitID, CurrentBedID -> currentBedID,
//           AttendingProviderID -> attendingProviderID); stray @Getter on StayID removed
//          (already covered by class-level @Data); StayStatus import updated.
package com.bedmaster.module.module_4.entity;

import com.bedmaster.module.module_4.enums.StayStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "Patient_Stay")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientStay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long stayID;

    private Long patientID;
    private LocalDateTime admissionDate;
    private Long currentUnitID;
    private Long currentBedID;
    private Long attendingProviderID;

    @Enumerated(EnumType.STRING)
    private StayStatus status;
}
