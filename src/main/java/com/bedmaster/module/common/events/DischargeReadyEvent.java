package com.bedmaster.module.common.events;

import com.bedmaster.module.module_1.entity.UserRole;
import org.springframework.context.ApplicationEvent;

import java.util.List;

// Fired by DischargePlanService.updatePlan when the plan status transitions to READY.
// Distinct from DischargeCompletedEvent (COMPLETED state) — this signals that the
// checklist is done and the patient is awaiting physical discharge, giving charge nurses
// and bed managers a heads-up before the bed is formally released.
public class DischargeReadyEvent extends ApplicationEvent {

    private final Long dischargeId;
    private final Long stayId;
    private final Long unitId;
    private final List<UserRole> targetRoles;

    public DischargeReadyEvent(Object source,
                               Long dischargeId,
                               Long stayId,
                               Long unitId,
                               List<UserRole> targetRoles) {
        super(source);
        this.dischargeId = dischargeId;
        this.stayId      = stayId;
        this.unitId      = unitId;
        this.targetRoles = targetRoles;
    }

    public Long getDischargeId()            { return dischargeId; }
    public Long getStayId()                 { return stayId; }
    public Long getUnitId()                 { return unitId; }
    public List<UserRole> getTargetRoles()  { return targetRoles; }
}
