// Purpose: JPA entity persisting a single bed assignment to a patient/request.
// Changed: package moved from com.bedmaster.bed_service.entity to com.bedmaster.module.module_4.entity;
//          import for AssignmentStatus updated to the module_4 namespace.
package com.bedmaster.module.module_4.entity;

import com.bedmaster.module.module_4.enums.AssignmentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "Bed_Assignments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BedAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long assignmentId;

    private Long requestId;
    private Long bedId;
    private Long unitId;
    private String assignedBy;
    private LocalDateTime assignedDate;

    @Enumerated(EnumType.STRING)
    private AssignmentStatus status;
}
