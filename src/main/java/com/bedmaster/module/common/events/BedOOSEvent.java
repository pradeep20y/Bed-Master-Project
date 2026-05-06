package com.bedmaster.module.common.events;

import com.bedmaster.module.module_1.entity.UserRole;
import org.springframework.context.ApplicationEvent;

import java.util.List;

// Fired by BedOOSService when a bed is placed Out-of-Service or released back into service.
// EventType distinguishes the two cases so a single listener can handle both with different messages.
public class BedOOSEvent extends ApplicationEvent {

    public enum EventType { CREATED, RELEASED }

    private final Long bedId;
    private final Long unitId;
    private final EventType eventType;
    private final String reason;           // OOSReason.name() — why the bed was pulled OOS
    private final List<UserRole> targetRoles;

    public BedOOSEvent(Object source, Long bedId, Long unitId,
                       EventType eventType, String reason, List<UserRole> targetRoles) {
        super(source);
        this.bedId       = bedId;
        this.unitId      = unitId;
        this.eventType   = eventType;
        this.reason      = reason;
        this.targetRoles = targetRoles;
    }

    public Long getBedId()                 { return bedId; }
    public Long getUnitId()                { return unitId; }
    public EventType getEventType()        { return eventType; }
    public String getReason()              { return reason; }
    public List<UserRole> getTargetRoles() { return targetRoles; }
}
