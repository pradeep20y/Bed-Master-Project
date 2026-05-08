// Purpose: bridges module_4 to module_9. Listens for BedAssignmentConfirmedEvent (published when a
//          BedAssignment is saved with status == CONFIRMED) and creates an in-app Notification
//          (Category.ASSIGNMENT) for every charge nurse linked to the receiving unit.
// Created : new file. Replaces the integration stub previously found at
//          module_9/integration/BedAssignmentServiceIntegration.java.
//          Listener fires AFTER_COMMIT in a fresh transaction (REQUIRES_NEW) so a notification
//          failure does not roll back the assignment — the Notification row is informational,
//          not a hard invariant. Mirrors BedReleaseNotificationListener.
package com.bedmaster.module.module_9.listener;

import com.bedmaster.module.common.events.BedAssignmentConfirmedEvent;
import com.bedmaster.module.module_1.repository.UserUnitRepository;
import com.bedmaster.module.module_9.enums.Category;
import com.bedmaster.module.module_9.service.NotificationService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class BedAssignmentNotificationListener {

    private final NotificationService notificationService;
    private final UserUnitRepository userUnitRepository;

    public BedAssignmentNotificationListener(NotificationService notificationService,
                                              UserUnitRepository userUnitRepository) {
        this.notificationService = notificationService;
        this.userUnitRepository = userUnitRepository;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onBedAssignmentConfirmed(BedAssignmentConfirmedEvent event) {
        userUnitRepository
            .findByUnitIdAndUser_RoleIn(event.getUnitId(), event.getTargetRoles())
            .forEach(userUnit -> notificationService.createNotification(
                userUnit.getUser().getId(),
                "Bed #" + event.getBedId() + " has been assigned for request #"
                        + event.getRequestId() + ". Patient incoming to your unit.",
                Category.ASSIGNMENT
            ));
    }
}
