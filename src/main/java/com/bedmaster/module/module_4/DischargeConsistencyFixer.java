package com.bedmaster.module.module_4;

import com.bedmaster.module.module_2.enums.BedStatus;
import com.bedmaster.module.module_2.repository.BedRepository;
import com.bedmaster.module.module_4.entity.PatientStay;
import com.bedmaster.module.module_4.enums.StayStatus;
import com.bedmaster.module.module_4.repository.PatientStayRepository;
import com.bedmaster.module.module_6.entity.CleanRequest;
import com.bedmaster.module.module_6.enums.CleanRequestType;
import com.bedmaster.module.module_6.enums.CleanStatus;
import com.bedmaster.module.module_6.repository.CleanRequestRepository;
import com.bedmaster.module.module_7.enums.DischargeStatus;
import com.bedmaster.module.module_7.repository.DischargePlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Fixes data inconsistencies that can arise when the event chain updates plan status
 * but the PatientStay / Bed / CleanRequest entities were never written.
 * Runs once on startup after all other beans are ready.
 *
 * Case 1 – Stay already DISCHARGED but bed still OCCUPIED  → set bed DIRTY, queue CleanRequest.
 * Case 2 – DischargePlan COMPLETED but PatientStay still ADMITTED → mark stay DISCHARGED,
 *           set bed DIRTY, queue CleanRequest (covers stays processed by the old flow).
 */
@Slf4j
@Component
@Order(100)
@RequiredArgsConstructor
public class DischargeConsistencyFixer implements ApplicationRunner {

    private final PatientStayRepository patientStayRepository;
    private final BedRepository bedRepository;
    private final DischargePlanRepository dischargePlanRepository;
    private final CleanRequestRepository cleanRequestRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        fixDischargedStaysWithOccupiedBeds();
        fixCompletedPlansWithAdmittedStays();
    }

    /** Case 1: stay is DISCHARGED but bed status was never updated. */
    private void fixDischargedStaysWithOccupiedBeds() {
        patientStayRepository.findAll().stream()
            .filter(s -> s.getStatus() == StayStatus.DISCHARGED && s.getCurrentBedID() != null)
            .forEach(stay -> bedRepository.findById(stay.getCurrentBedID()).ifPresent(bed -> {
                if (bed.getStatus() == BedStatus.OCCUPIED) {
                    bed.setStatus(BedStatus.DIRTY);
                    bedRepository.save(bed);
                    log.warn("Fixed stuck bed {}: OCCUPIED after discharge of stay {}",
                            bed.getBedID(), stay.getStayID());
                    ensureCleanRequest(bed.getBedID());
                }
            }));
    }

    /** Case 2: discharge plan is COMPLETED but PatientStay is still ADMITTED. */
    private void fixCompletedPlansWithAdmittedStays() {
        dischargePlanRepository.findAllByStatus(DischargeStatus.COMPLETED).forEach(plan -> {
            patientStayRepository.findById(plan.getStayID()).ifPresent(stay -> {
                if (stay.getStatus() == StayStatus.ADMITTED) {
                    stay.setStatus(StayStatus.DISCHARGED);
                    patientStayRepository.save(stay);
                    log.warn("Fixed stay {}: plan COMPLETED but stay was still ADMITTED", stay.getStayID());

                    if (stay.getCurrentBedID() != null) {
                        bedRepository.findById(stay.getCurrentBedID()).ifPresent(bed -> {
                            if (bed.getStatus() == BedStatus.OCCUPIED) {
                                bed.setStatus(BedStatus.DIRTY);
                                bedRepository.save(bed);
                                log.warn("Fixed stuck bed {}: OCCUPIED after completed discharge of stay {}",
                                        bed.getBedID(), stay.getStayID());
                            }
                            // Queue a clean request regardless of whether the bed was OCCUPIED or already DIRTY
                            ensureCleanRequest(bed.getBedID());
                        });
                    }
                }
            });
        });
    }

    /**
     * Creates a Queued CleanRequest for the given bed if no active (Queued or InProgress)
     * request already exists. This makes the bed visible in the EVS queue without
     * changing the bed's status (which stays DIRTY until EVS starts cleaning).
     */
    private void ensureCleanRequest(Long bedId) {
        List<CleanRequest> active = cleanRequestRepository.findByBedIDAndStatusIn(
                bedId, List.of(CleanStatus.Queued, CleanStatus.InProgress));
        if (active.isEmpty()) {
            cleanRequestRepository.save(CleanRequest.builder()
                    .bedID(bedId)
                    .requestType(CleanRequestType.DischargeClean)
                    .requestedBy(0L)
                    .requestedDate(Instant.now())
                    .status(CleanStatus.Queued)
                    .notes("Auto-queued on startup by DischargeConsistencyFixer")
                    .build());
            log.info("Queued CleanRequest for bed {} (startup fix)", bedId);
        }
    }
}
