// Purpose: incoming payload for assigning a bed to a patient/request.
// Changed: package moved from com.bedmaster.bed_service.dto.request to com.bedmaster.module.module_4.dto.request;
//          AssignmentStatus import updated to the module_4 namespace;
//          unitId field added so BedAssignmentService can populate PatientStay.currentUnitID
//          and so module_9's BedAssignmentNotificationListener can resolve which unit's
//          charge nurses to notify on CONFIRMED assignments.
package com.bedmaster.module.module_4.dto.request;

import com.bedmaster.module.module_4.enums.AssignmentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Request body for assigning a bed to a patient")
public class BedAssignmentRequest {

    @NotNull(message = "Request ID is required")
    @Schema(description = "Patient/request identifier", example = "1001")
    private Long requestId;

    @NotNull(message = "Bed ID is required")
    @Schema(description = "Bed to assign", example = "201")
    private Long bedId;

    @NotNull(message = "Unit ID is required")
    @Schema(description = "Unit the bed belongs to (used to resolve the receiving charge nurse)", example = "10")
    private Long unitId;

    @NotBlank(message = "Assigned by is required")
    @Schema(description = "Name or ID of the staff assigning the bed", example = "Dr. Smith")
    private String assignedBy;

    @NotNull(message = "Status is required")
    @Schema(description = "Initial assignment status", example = "CONFIRMED")
    private AssignmentStatus status;
}
