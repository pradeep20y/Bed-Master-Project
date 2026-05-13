package com.bedmaster.module.module_9.listener;

import com.bedmaster.module.common.events.DischargeReadyEvent;
import com.bedmaster.module.module_1.repository.UserUnitRepository;
import com.bedmaster.module.module_9.enums.Category;
import com.bedmaster.module.module_9.service.NotificationService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// Listens for DischargeReadyEvent (fired when a DischargePlan transitions to READY).
// Distinct from DischargeNotificationListener (COMPLETED state) — this is the earlier
// signal that the patient's checklist is done and physical discharge is imminent,
// giving the unit time to coordinate before the bed is formally released.
@Component
public class DischargeReadyNotificationListener {

    private final NotificationService notificationService;
    private final UserUnitRepository userUnitRepository;

    public DischargeReadyNotificationListener(NotificationService notificationService,
                                              UserUnitRepository userUnitRepository) {
        this.notificationService = notificationService;
        this.userUnitRepository  = userUnitRepository;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onDischargeReady(DischargeReadyEvent event) {
        String message = "Discharge plan #" + event.getDischargeId()
                + " is READY for Stay #" + event.getStayId()
                + ". Patient is cleared — please initiate discharge process.";

        userUnitRepository
                .findByUnitIdAndUser_RoleIn(event.getUnitId(), event.getTargetRoles())
                .forEach(userUnit -> notificationService.createNotification(
                        userUnit.getUser().getId(),
                        message,
                        Category.DISCHARGE
                ));
    }
}
