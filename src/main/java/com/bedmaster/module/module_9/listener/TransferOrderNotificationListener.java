package com.bedmaster.module.module_9.listener;

import com.bedmaster.module.common.events.TransferOrderEvent;
import com.bedmaster.module.module_1.repository.UserUnitRepository;
import com.bedmaster.module.module_9.enums.Category;
import com.bedmaster.module.module_9.service.NotificationService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// Listens for TransferOrderEvent at two lifecycle points:
//   REQUESTED — notifies the receiving unit (toUnit) charge nurses and bed managers so they
//               can prepare for the incoming patient.
//   APPROVED  — notifies both the sending unit (fromUnit) and receiving unit (toUnit) so the
//               sending charge nurse can prepare the patient and the receiving unit confirms readiness.
@Component
public class TransferOrderNotificationListener {

    private final NotificationService notificationService;
    private final UserUnitRepository userUnitRepository;

    public TransferOrderNotificationListener(NotificationService notificationService,
                                             UserUnitRepository userUnitRepository) {
        this.notificationService = notificationService;
        this.userUnitRepository  = userUnitRepository;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onTransferOrderEvent(TransferOrderEvent event) {
        if (event.getEventType() == TransferOrderEvent.EventType.REQUESTED) {
            String message = "Transfer #" + event.getTransferId()
                    + " requested for Stay #" + event.getStayId()
                    + ". Patient pending transfer to your unit.";

            notifyUnit(event.getToUnitId(), event, message);

        } else if (event.getEventType() == TransferOrderEvent.EventType.APPROVED) {
            String toMessage = "Transfer #" + event.getTransferId()
                    + " approved. Patient (Stay #" + event.getStayId()
                    + ") is incoming — please prepare the receiving bed.";

            String fromMessage = "Transfer #" + event.getTransferId()
                    + " approved. Prepare patient (Stay #" + event.getStayId()
                    + ") for departure from your unit.";

            notifyUnit(event.getToUnitId(), event, toMessage);
            notifyUnit(event.getFromUnitId(), event, fromMessage);
        }
    }

    private void notifyUnit(Long unitId, TransferOrderEvent event, String message) {
        userUnitRepository
                .findByUnitIdAndUser_RoleIn(unitId, event.getTargetRoles())
                .forEach(userUnit -> notificationService.createNotification(
                        userUnit.getUser().getId(),
                        message,
                        Category.TRANSFER
                ));
    }
}
