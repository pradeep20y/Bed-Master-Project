package com.bedmaster.module.common.events;

import com.bedmaster.module.module_1.entity.UserRole;
import org.springframework.context.ApplicationEvent;

import java.util.List;

public class BedReleasedEvent extends ApplicationEvent {

    private final Long stayID;
    private final Long bedId;
    private final Long unitId;
    private final List<UserRole> targetRoles;

    public BedReleasedEvent(Object source, Long stayID, Long bedId, Long unitId, List<UserRole> targetRoles) {
        super(source);
        this.stayID = stayID;
        this.bedId = bedId;
        this.unitId = unitId;
        this.targetRoles = targetRoles;
    }

    public Long getStayID()              { return stayID; }
    public Long getBedId()               { return bedId; }
    public Long getUnitId()              { return unitId; }
    public List<UserRole> getTargetRoles() { return targetRoles; }
}
