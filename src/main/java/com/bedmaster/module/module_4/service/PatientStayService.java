package com.bedmaster.module.module_4.service;

import com.bedmaster.module.common.events.PatientDischargedEvent;
import com.bedmaster.module.common.exceptions.BadRequestException;
import com.bedmaster.module.module_1.annotation.AuditLog;
import com.bedmaster.module.common.exceptions.ResourceNotFoundException;
import com.bedmaster.module.module_2.entity.Bed;
import com.bedmaster.module.module_2.enums.BedStatus;
import com.bedmaster.module.module_2.repository.BedRepository;
import com.bedmaster.module.module_4.dto.response.BedStatusResponse;
import com.bedmaster.module.module_4.dto.response.PatientStayResponse;
import com.bedmaster.module.module_4.entity.PatientStay;
import com.bedmaster.module.module_4.enums.StayStatus;
import com.bedmaster.module.module_4.repository.PatientStayRepository;
import com.bedmaster.module.module_6.entity.CleanRequest;
import com.bedmaster.module.module_6.enums.CleanRequestType;
import com.bedmaster.module.module_6.enums.CleanStatus;
import com.bedmaster.module.module_6.repository.CleanRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientStayService {

    private final PatientStayRepository patientStayRepository;
    private final BedRepository bedRepository;
    private final CleanRequestRepository cleanRequestRepository;
    private final ApplicationEventPublisher eventPublisher;

    public List<PatientStayResponse> getAllPatientStays() {
        log.debug("Fetching all patient stays");
        return patientStayRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public PatientStayResponse getPatientStay(Long stayId) {
        log.debug("Fetching patient stay with id {}", stayId);
        return toResponse(findById(stayId));
    }

    @AuditLog(action = "DISCHARGE_PATIENT")
    @Transactional
    public PatientStayResponse dischargePatient(Long stayId) {
        log.info("Discharging patient with stay id {}", stayId);
        PatientStay stay = findById(stayId);
        if (stay.getStatus() == StayStatus.DISCHARGED) {
            log.warn("Attempted to discharge already-discharged patient with stay id {}", stayId);
            throw new BadRequestException("Patient with stay id " + stayId + " is already discharged");
        }
        stay.setStatus(StayStatus.DISCHARGED);
        PatientStay saved = patientStayRepository.save(stay);
        log.info("Patient with stay id {} successfully discharged from bed {}", stayId, saved.getCurrentBedID());

        if (saved.getCurrentBedID() != null) {
            bedRepository.findById(saved.getCurrentBedID()).ifPresent(bed -> {
                if (bed.getStatus() == BedStatus.OCCUPIED) {
                    bed.setStatus(BedStatus.DIRTY);
                    bedRepository.save(bed);
                    log.info("Bed {} set to DIRTY after discharge of stay {}", bed.getBedID(), stayId);
                }
                // Automatically queue a clean request so EVS sees it immediately.
                // Only create one if no active (Queued or InProgress) request exists for this bed.
                List<CleanRequest> active = cleanRequestRepository.findByBedIDAndStatusIn(
                        bed.getBedID(), List.of(CleanStatus.Queued, CleanStatus.InProgress));
                if (active.isEmpty()) {
                    cleanRequestRepository.save(CleanRequest.builder()
                            .bedID(bed.getBedID())
                            .requestType(CleanRequestType.DischargeClean)
                            .requestedBy(0L)
                            .requestedDate(Instant.now())
                            .status(CleanStatus.Queued)
                            .build());
                    log.info("CleanRequest auto-created for bed {} after discharge of stay {}", bed.getBedID(), stayId);
                }
            });
        }

        eventPublisher.publishEvent(new PatientDischargedEvent(
                this,
                saved.getStayID(),
                saved.getCurrentBedID(),
                saved.getCurrentUnitID()
        ));

        return toResponse(saved);
    }

    public BedStatusResponse getBedStatus(Long bedId) {
        log.debug("Checking status for bed {}", bedId);
        PatientStay stay = patientStayRepository
                .findFirstByCurrentBedIDAndStatusOrderByAdmissionDateDesc(bedId, StayStatus.ADMITTED)
                .orElse(null);
        if (stay == null) {
            log.debug("Bed {} is AVAILABLE", bedId);
            return BedStatusResponse.builder()
                    .bedId(bedId)
                    .status("AVAILABLE")
                    .build();
        }
        log.debug("Bed {} is {} (patient {})", bedId, stay.getStatus(), stay.getPatientID());
        return BedStatusResponse.builder()
                .bedId(bedId)
                .status(stay.getStatus().name())
                .patientId(stay.getPatientID())
                .build();
    }

    private PatientStay findById(Long stayId) {
        return patientStayRepository.findById(stayId)
                .orElseThrow(() -> {
                    log.warn("Patient stay not found with id {}", stayId);
                    return new ResourceNotFoundException("Patient stay not found with id: " + stayId);
                });
    }

    private PatientStayResponse toResponse(PatientStay stay) {
        return PatientStayResponse.builder()
                .stayId(stay.getStayID())
                .patientId(stay.getPatientID())
                .admissionDate(stay.getAdmissionDate())
                .currentUnitId(stay.getCurrentUnitID())
                .currentBedId(stay.getCurrentBedID())
                .attendingProviderId(stay.getAttendingProviderID())
                .status(stay.getStatus())
                .build();
    }
}
