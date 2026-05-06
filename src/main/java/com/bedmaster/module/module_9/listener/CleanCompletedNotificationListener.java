package com.bedmaster.module.module_9.listener;

import com.bedmaster.module.common.events.CleanCompletedEvent;
import com.bedmaster.module.module_1.repository.UserUnitRepository;
import com.bedmaster.module.module_9.enums.Category;
import com.bedmaster.module.module_9.service.NotificationService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// Listens for CleanCompletedEvent (fired when EVS marks a bed clean).
// Notifies Bed Manager and Charge Nurse on that unit so they can assign the bed.
@Component
public class CleanCompletedNotificationListener {

    private final NotificationService notificationService;
    private final UserUnitRepository userUnitRepository;

    public CleanCompletedNotificationListener(NotificationService notificationService,
                                              UserUnitRepository userUnitRepository) {
        this.notificationService = notificationService;
        this.userUnitRepository  = userUnitRepository;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onCleanCompleted(CleanCompletedEvent event) {
        userUnitRepository
                .findByUnitIdAndUser_RoleIn(event.getUnitId(), event.getTargetRoles())
                .forEach(userUnit -> notificationService.createNotification(
                        userUnit.getUser().getId(),
                        "Bed #" + event.getBedId() + " is clean and ready for assignment.",
                        Category.CLEANING
                ));
    }
}
