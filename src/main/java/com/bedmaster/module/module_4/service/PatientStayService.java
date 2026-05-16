// Purpose: business logic for reading patient stays, discharging patients, and reporting bed status.
// Changed: package moved from com.bedmaster.bed_service.service to com.bedmaster.module.module_4.service;
//          DTO/entity/enum/repository imports updated to the module_4 namespace;
//          ResourceNotFoundException and BadRequestException now sourced from
//          com.bedmaster.module.common.exceptions (the local module_4 copies were deleted);
//          Lombok-generated getters updated for the renamed camelCase PatientStay fields
//          (getStayID, getPatientID, getAdmissionDate, getCurrentUnitID, getCurrentBedID,
//           getAttendingProviderID);
//          dischargePatient now publishes PatientDischargedEvent so module_7 can auto-create
//          a BedRelease (which in turn fires BedReleasedEvent and notifies EVS via module_9).
//          ApplicationEventPublisher is injected via @RequiredArgsConstructor.
package com.bedmaster.module.module_4.service;

import com.bedmaster.module.common.events.PatientDischargedEvent;
import com.bedmaster.module.common.exceptions.BadRequestException;
import com.bedmaster.module.module_1.annotation.AuditLog;
import com.bedmaster.module.common.exceptions.ResourceNotFoundException;
import com.bedmaster.module.module_4.dto.response.BedStatusResponse;
import com.bedmaster.module.module_4.dto.response.PatientStayResponse;
import com.bedmaster.module.module_4.entity.PatientStay;
import com.bedmaster.module.module_4.enums.StayStatus;
import com.bedmaster.module.module_4.repository.PatientStayRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientStayService {

    private final PatientStayRepository patientStayRepository;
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
        PatientStayResponse response = toResponse(saved);
        log.info("Patient with stay id {} successfully discharged from bed {}", stayId, saved.getCurrentBedID());

        // Trigger downstream BedRelease creation in module_7. The listener runs synchronously
        // in this transaction, so a failure to create the release rolls back the discharge —
        // ensuring PatientStay.DISCHARGED and BedRelease never drift apart.
        eventPublisher.publishEvent(new PatientDischargedEvent(
                this,
                saved.getStayID(),
                saved.getCurrentBedID(),
                saved.getCurrentUnitID()
        ));

        return response;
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
