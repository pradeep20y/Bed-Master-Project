package com.bedmaster.module.module_9.listener;

import com.bedmaster.module.common.events.BedReleasedEvent;
import com.bedmaster.module.module_1.repository.UserUnitRepository;
import com.bedmaster.module.module_9.enums.Category;
import com.bedmaster.module.module_9.service.NotificationService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class BedReleaseNotificationListener {

    private final NotificationService notificationService;
    private final UserUnitRepository userUnitRepository;

    public BedReleaseNotificationListener(NotificationService notificationService,
                                          UserUnitRepository userUnitRepository) {
        this.notificationService = notificationService;
        this.userUnitRepository = userUnitRepository;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onBedReleased(BedReleasedEvent event) {
        userUnitRepository
            .findByUnitIdAndUser_RoleIn(event.getUnitId(), event.getTargetRoles())
            .forEach(userUnit -> notificationService.createNotification(
                userUnit.getUser().getId(),
                "Bed #" + event.getBedId() + " is vacant (Stay #" + event.getStayID() + "). Cleaning required.",
                Category.CLEANING
            ));
    }
}
