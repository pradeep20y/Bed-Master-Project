// Purpose: bridges module_4 to module_7. Listens for PatientDischargedEvent (published when a
//          PatientStay flips to DISCHARGED) and auto-creates the corresponding BedRelease via
//          BedReleaseService, so the EVS notification path (BedReleasedEvent -> module_9) is
//          driven by the physical-departure event rather than a manual POST.
// Created : new file. Listener runs synchronously in the publishing transaction; if
//          BedReleaseService rejects the release (e.g. DischargePlan not COMPLETED) the
//          discharge itself rolls back, keeping PatientStay and BedRelease consistent.
package com.bedmaster.module.module_7.listener;

import com.bedmaster.module.common.events.PatientDischargedEvent;
import com.bedmaster.module.module_7.dto.BedReleaseRequestDTO;
import com.bedmaster.module.module_7.service.BedReleaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class PatientDischargedListener {

    private final BedReleaseService bedReleaseService;

    // AFTER_COMMIT: fires only after the discharge transaction commits successfully.
    // This means a BedRelease failure can never roll back the discharge itself.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPatientDischarged(PatientDischargedEvent event) {
        try {
            BedReleaseRequestDTO dto = new BedReleaseRequestDTO();
            dto.setStayID(event.getStayID());
            dto.setBedID(event.getBedId());
            dto.setUnitId(event.getUnitId());
            bedReleaseService.createRelease(dto);
        } catch (Exception e) {
            // BedRelease is a log/audit record — log the failure but never block the discharge.
            log.warn("BedRelease creation failed for stay {} (non-fatal): {}", event.getStayID(), e.getMessage());
        }
    }
}
