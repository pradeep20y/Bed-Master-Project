package com.bedmaster.module.common.events;

import com.bedmaster.module.module_1.entity.UserRole;
import org.springframework.context.ApplicationEvent;

import java.util.List;

// Fired by AdmissionRequestServiceImpl when a new admission request is saved with an
// IsolationFlag other than None. There is no unitId at this stage (bed not yet assigned),
// so the listener resolves target users by role across the whole system.
public class IsolationAlertEvent extends ApplicationEvent {

    private final Long requestId;
    private final Long patientId;
    private final String isolationFlag;
    private final List<UserRole> targetRoles;

    public IsolationAlertEvent(Object source,
                               Long requestId,
                               Long patientId,
                               String isolationFlag,
                               List<UserRole> targetRoles) {
        super(source);
        this.requestId    = requestId;
        this.patientId    = patientId;
        this.isolationFlag = isolationFlag;
        this.targetRoles  = targetRoles;
    }

    public Long getRequestId()              { return requestId; }
    public Long getPatientId()              { return patientId; }
    public String getIsolationFlag()        { return isolationFlag; }
    public List<UserRole> getTargetRoles()  { return targetRoles; }
}
