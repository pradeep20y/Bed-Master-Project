package com.bedmaster.module.common.events;

import com.bedmaster.module.module_1.entity.UserRole;
import org.springframework.context.ApplicationEvent;

import java.util.List;

// Fired by TransferOrderService at two lifecycle points:
//   REQUESTED — when a new transfer order is created; notifies the receiving unit's charge nurse.
//   APPROVED  — when the order is approved; notifies both units' charge nurses and the bed manager.
public class TransferOrderEvent extends ApplicationEvent {

    public enum EventType { REQUESTED, APPROVED }

    private final Long transferId;
    private final Long stayId;
    private final Long fromUnitId;
    private final Long toUnitId;
    private final EventType eventType;
    private final List<UserRole> targetRoles;

    public TransferOrderEvent(Object source,
                              Long transferId,
                              Long stayId,
                              Long fromUnitId,
                              Long toUnitId,
                              EventType eventType,
                              List<UserRole> targetRoles) {
        super(source);
        this.transferId  = transferId;
        this.stayId      = stayId;
        this.fromUnitId  = fromUnitId;
        this.toUnitId    = toUnitId;
        this.eventType   = eventType;
        this.targetRoles = targetRoles;
    }

    public Long getTransferId()             { return transferId; }
    public Long getStayId()                 { return stayId; }
    public Long getFromUnitId()             { return fromUnitId; }
    public Long getToUnitId()               { return toUnitId; }
    public EventType getEventType()         { return eventType; }
    public List<UserRole> getTargetRoles()  { return targetRoles; }
}
