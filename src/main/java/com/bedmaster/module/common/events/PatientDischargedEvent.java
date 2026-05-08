// Purpose: domain event signalling that a patient has physically left the bed.
//          Published by module_4 (PatientStayService.dischargePatient) and consumed by
//          module_7 (PatientDischargedListener) to auto-create a BedRelease, which in
//          turn fires BedReleasedEvent and notifies EVS via module_9.
// Created : new file added as part of wiring module_4 patient discharge to module_7
//           bed release. Mirrors the shape of BedReleasedEvent.
package com.bedmaster.module.common.events;

import org.springframework.context.ApplicationEvent;

public class PatientDischargedEvent extends ApplicationEvent {

    private final Long stayID;
    private final Long bedId;
    private final Long unitId;

    public PatientDischargedEvent(Object source, Long stayID, Long bedId, Long unitId) {
        super(source);
        this.stayID = stayID;
        this.bedId = bedId;
        this.unitId = unitId;
    }

    public Long getStayID() { return stayID; }
    public Long getBedId()  { return bedId; }
    public Long getUnitId() { return unitId; }
}
