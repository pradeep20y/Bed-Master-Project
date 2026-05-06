package com.bedmaster.module.module_9.listener;

import com.bedmaster.module.common.events.BedOOSEvent;
import com.bedmaster.module.module_1.repository.UserUnitRepository;
import com.bedmaster.module.module_9.enums.Category;
import com.bedmaster.module.module_9.service.NotificationService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// Listens for BedOOSEvent (fired when a bed is placed OOS or released back into service).
// CREATED → notifies Bed Manager only (operational awareness).
// RELEASED → notifies Bed Manager + Charge Nurse (bed may now be available for assignment).
@Component
public class BedOOSNotificationListener {

    private final NotificationService notificationService;
    private final UserUnitRepository userUnitRepository;

    public BedOOSNotificationListener(NotificationService notificationService,
                                      UserUnitRepository userUnitRepository) {
        this.notificationService = notificationService;
        this.userUnitRepository  = userUnitRepository;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onBedOOSEvent(BedOOSEvent event) {
        String message = buildMessage(event);

        userUnitRepository
                .findByUnitIdAndUser_RoleIn(event.getUnitId(), event.getTargetRoles())
                .forEach(userUnit -> notificationService.createNotification(
                        userUnit.getUser().getId(),
                        message,
                        Category.CLEANING
                ));
    }

    private String buildMessage(BedOOSEvent event) {
        if (event.getEventType() == BedOOSEvent.EventType.CREATED) {
            return "Bed #" + event.getBedId()
                    + " has been placed Out of Service. Reason: " + event.getReason();
        } else {
            return "Bed #" + event.getBedId()
                    + " has been released from Out of Service and is back in service.";
        }
    }
}
