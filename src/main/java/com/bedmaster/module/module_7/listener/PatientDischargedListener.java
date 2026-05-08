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
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class PatientDischargedListener {

    private final BedReleaseService bedReleaseService;

    public PatientDischargedListener(BedReleaseService bedReleaseService) {
        this.bedReleaseService = bedReleaseService;
    }

    @EventListener
    public void onPatientDischarged(PatientDischargedEvent event) {
        BedReleaseRequestDTO dto = new BedReleaseRequestDTO();
        dto.setStayID(event.getStayID());
        dto.setBedID(event.getBedId());
        dto.setUnitId(event.getUnitId());
        bedReleaseService.createRelease(dto);
    }
}
