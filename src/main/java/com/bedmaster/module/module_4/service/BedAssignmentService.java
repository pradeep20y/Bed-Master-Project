// Purpose: business logic for assigning beds to patients and tracking the resulting PatientStay record.
// Changed: package moved from com.bedmaster.bed_service.service to com.bedmaster.module.module_4.service;
//          DTO/entity/enum/repository imports updated to the module_4 namespace;
//          ResourceNotFoundException now sourced from com.bedmaster.module.common.exceptions
//          (local copy in module_4 was deleted to avoid duplicating the shared advice);
//          PatientStay builder calls updated for the renamed camelCase fields
//          (PatientID -> patientID, AdmissionDate -> admissionDate, CurrentBedID -> currentBedID);
//          PatientStay.currentUnitID is now populated from request.getUnitId() (previously left null);
//          response builder echoes unitId for symmetry with the request DTO;
//          ApplicationEventPublisher injected; BedAssignmentConfirmedEvent published when the
//          newly-saved assignment status is CONFIRMED, so module_9 can notify the receiving
//          unit's charge nurses (HELD and CANCELLED do not page).
package com.bedmaster.module.module_4.service;

import com.bedmaster.module.common.events.BedAssignmentConfirmedEvent;
import com.bedmaster.module.common.exceptions.ResourceNotFoundException;
import com.bedmaster.module.module_1.annotation.AuditLog;
import com.bedmaster.module.module_1.entity.UserRole;
import com.bedmaster.module.module_4.dto.request.BedAssignmentRequest;
import com.bedmaster.module.module_4.dto.response.BedAssignmentResponse;
import com.bedmaster.module.module_4.entity.BedAssignment;
import com.bedmaster.module.module_4.entity.PatientStay;
import com.bedmaster.module.module_4.enums.AssignmentStatus;
import com.bedmaster.module.module_4.enums.StayStatus;
import com.bedmaster.module.module_4.repository.BedAssignmentRepository;
import com.bedmaster.module.module_4.repository.PatientStayRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BedAssignmentService {

    private final BedAssignmentRepository bedAssignmentRepository;
    private final PatientStayRepository patientStayRepository;
    private final ApplicationEventPublisher eventPublisher;

    @AuditLog(action = "ASSIGN_BED")
    @Transactional
    public BedAssignmentResponse assignBed(BedAssignmentRequest request) {
        log.info("Assigning bed {} (unit {}) to patient/request {}",
                request.getBedId(), request.getUnitId(), request.getRequestId());

        BedAssignment assignment = BedAssignment.builder()
                .requestId(request.getRequestId())
                .bedId(request.getBedId())
                .unitId(request.getUnitId())
                .assignedBy(request.getAssignedBy())
                .status(request.getStatus())
                .assignedDate(LocalDateTime.now())
                .build();

        BedAssignment saved = bedAssignmentRepository.save(assignment);
        log.debug("BedAssignment saved with id {}", saved.getAssignmentId());

        PatientStay stay = PatientStay.builder()
                .patientID(saved.getRequestId())
                .admissionDate(LocalDateTime.now())
                .currentBedID(saved.getBedId())
                .currentUnitID(request.getUnitId())
                .status(StayStatus.ADMITTED)
                .build();
        patientStayRepository.save(stay);
        log.info("Patient {} admitted to bed {} in unit {}",
                saved.getRequestId(), saved.getBedId(), request.getUnitId());

        // Notify receiving unit's charge nurses only when the assignment is actually CONFIRMED.
        // HELD is a tentative reservation and CANCELLED never reaches the patient.
        if (saved.getStatus() == AssignmentStatus.CONFIRMED) {
            eventPublisher.publishEvent(new BedAssignmentConfirmedEvent(
                    this,
                    saved.getAssignmentId(),
                    saved.getRequestId(),
                    saved.getBedId(),
                    request.getUnitId(),
                    List.of(UserRole.ROLE_CHARGE_NURSE)
            ));
        }

        return toResponse(saved, request.getUnitId());
    }

    public List<BedAssignmentResponse> getAssignments() {
        log.debug("Fetching all bed assignments");
        return bedAssignmentRepository.findAll()
                .stream()
                .map(a -> toResponse(a, a.getUnitId()))
                .toList();
    }

    public BedAssignmentResponse getAssignmentById(Long id) {
        log.debug("Fetching bed assignment with id {}", id);
        BedAssignment assignment = bedAssignmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Bed assignment not found with id {}", id);
                    return new ResourceNotFoundException("Bed assignment not found with id: " + id);
                });
        return toResponse(assignment, assignment.getUnitId());
    }

    private BedAssignmentResponse toResponse(BedAssignment a, Long unitId) {
        return BedAssignmentResponse.builder()
                .assignmentId(a.getAssignmentId())
                .requestId(a.getRequestId())
                .bedId(a.getBedId())
                .unitId(unitId)
                .assignedBy(a.getAssignedBy())
                .assignedDate(a.getAssignedDate())
                .status(a.getStatus())
                .build();
    }
}
