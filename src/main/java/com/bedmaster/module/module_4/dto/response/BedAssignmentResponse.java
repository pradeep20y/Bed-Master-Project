// Purpose: outgoing payload describing a saved bed assignment.
// Changed: package moved from com.bedmaster.bed_service.dto.response to com.bedmaster.module.module_4.dto.response;
//          AssignmentStatus import updated to the module_4 namespace;
//          unitId field echoed back so clients see the unit the assignment was recorded against.
package com.bedmaster.module.module_4.dto.response;

import com.bedmaster.module.module_4.enums.AssignmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BedAssignmentResponse {
    private Long assignmentId;
    private Long requestId;
    private Long bedId;
    private Long unitId;
    private String assignedBy;
    private LocalDateTime assignedDate;
    private AssignmentStatus status;
}
