package com.bedmaster.module.module_9.listener;

import com.bedmaster.module.common.events.IsolationAlertEvent;
import com.bedmaster.module.module_1.repository.UserRepo;
import com.bedmaster.module.module_9.enums.Category;
import com.bedmaster.module.module_9.service.NotificationService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// Listens for IsolationAlertEvent (fired when an admission request carries an isolation flag).
// There is no unitId at this stage, so target users are resolved by role across the whole
// system via UserRepo.findByRoleIn rather than the unit-scoped UserUnitRepository.
@Component
public class IsolationAlertNotificationListener {

    private final NotificationService notificationService;
    private final UserRepo userRepo;

    public IsolationAlertNotificationListener(NotificationService notificationService,
                                              UserRepo userRepo) {
        this.notificationService = notificationService;
        this.userRepo            = userRepo;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onIsolationAlert(IsolationAlertEvent event) {
        String message = "Isolation alert: Request #" + event.getRequestId()
                + " (Patient #" + event.getPatientId() + ") requires "
                + event.getIsolationFlag() + " precautions. Assign an appropriate bed.";

        userRepo.findByRoleIn(event.getTargetRoles())
                .forEach(user -> notificationService.createNotification(
                        user.getId(),
                        message,
                        Category.ISOLATION
                ));
    }
}
