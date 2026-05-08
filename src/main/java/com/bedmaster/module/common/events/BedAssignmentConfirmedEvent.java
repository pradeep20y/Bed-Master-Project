// Purpose: domain event signalling that a bed assignment has been CONFIRMED. Published by
//          module_4 (BedAssignmentService.assignBed) when status == CONFIRMED, and consumed
//          by module_9 (BedAssignmentNotificationListener) to notify the receiving unit's
//          charge nurses that a patient is incoming.
// Created : new file added as part of wiring module_4 bed-assignment confirmation to the
//           module_9 in-app notification path. Mirrors the shape of BedReleasedEvent.
package com.bedmaster.module.common.events;

import com.bedmaster.module.module_1.entity.UserRole;
import org.springframework.context.ApplicationEvent;

import java.util.List;

public class BedAssignmentConfirmedEvent extends ApplicationEvent {

    private final Long assignmentId;
    private final Long requestId;
    private final Long bedId;
    private final Long unitId;
    private final List<UserRole> targetRoles;

    public BedAssignmentConfirmedEvent(Object source,
                                       Long assignmentId,
                                       Long requestId,
                                       Long bedId,
                                       Long unitId,
                                       List<UserRole> targetRoles) {
        super(source);
        this.assignmentId = assignmentId;
        this.requestId = requestId;
        this.bedId = bedId;
        this.unitId = unitId;
        this.targetRoles = targetRoles;
    }

    public Long getAssignmentId()           { return assignmentId; }
    public Long getRequestId()              { return requestId; }
    public Long getBedId()                  { return bedId; }
    public Long getUnitId()                 { return unitId; }
    public List<UserRole> getTargetRoles()  { return targetRoles; }
}
