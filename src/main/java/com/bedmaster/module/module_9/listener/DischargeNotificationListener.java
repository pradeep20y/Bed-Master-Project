package com.bedmaster.module.module_9.listener;

import com.bedmaster.module.common.events.DischargeCompletedEvent;
import com.bedmaster.module.module_1.repository.UserUnitRepository;
import com.bedmaster.module.module_9.enums.Category;
import com.bedmaster.module.module_9.service.NotificationService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class DischargeNotificationListener {

    private final NotificationService notificationService;
    private final UserUnitRepository userUnitRepository;

    public DischargeNotificationListener(NotificationService notificationService,
                                         UserUnitRepository userUnitRepository) {
        this.notificationService = notificationService;
        this.userUnitRepository = userUnitRepository;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onDischargeCompleted(DischargeCompletedEvent event) {
        userUnitRepository
            .findByUnitIdAndUser_RoleIn(event.getUnitId(), event.getTargetRoles())
            .forEach(userUnit -> notificationService.createNotification(
                userUnit.getUser().getId(),
                "Patient Stay #" + event.getStayID() + " discharge completed",
                Category.DISCHARGE
            ));
    }
}
