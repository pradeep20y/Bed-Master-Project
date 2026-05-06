package com.bedmaster.module.common.events;

import com.bedmaster.module.module_1.entity.UserRole;
import org.springframework.context.ApplicationEvent;

import java.util.List;

// Fired by CleanRequestService.completeClean() after a bed has been cleaned.
// Carries the bedId and unitId so the listener can find the right users to notify.
public class CleanCompletedEvent extends ApplicationEvent {

    private final Long bedId;
    private final Long unitId;
    private final List<UserRole> targetRoles;

    public CleanCompletedEvent(Object source, Long bedId, Long unitId, List<UserRole> targetRoles) {
        super(source);
        this.bedId   = bedId;
        this.unitId  = unitId;
        this.targetRoles = targetRoles;
    }

    public Long getBedId()                   { return bedId; }
    public Long getUnitId()                  { return unitId; }
    public List<UserRole> getTargetRoles()   { return targetRoles; }
}
