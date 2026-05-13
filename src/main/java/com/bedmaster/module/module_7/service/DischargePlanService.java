// Wired to module_4: createPlan now validates the incoming stayID against PatientStayRepository
// before persisting, so a DischargePlan can never be created for a non-existent PatientStay.
// Added: PatientStayRepository dependency (constructor-injected) and an existsById check in createPlan
// that throws ResourceNotFoundException when the stay is missing.
package com.bedmaster.module.module_7.service;

import com.bedmaster.module.common.events.DischargeCompletedEvent;
import com.bedmaster.module.common.events.DischargeReadyEvent;
import com.bedmaster.module.common.exceptions.BusinessRuleViolationException;
import com.bedmaster.module.common.exceptions.ResourceNotFoundException;
import com.bedmaster.module.module_1.annotation.AuditLog;
import com.bedmaster.module.module_1.entity.UserRole;
import com.bedmaster.module.module_4.repository.PatientStayRepository;
import com.bedmaster.module.module_7.dto.DischargePlanRequestDTO;
import com.bedmaster.module.module_7.dto.DischargePlanResponseDTO;
import com.bedmaster.module.module_7.entity.DischargePlan;
import com.bedmaster.module.module_7.enums.DischargeStatus;
import com.bedmaster.module.module_7.mapper.DischargePlanMapper;
import com.bedmaster.module.module_7.repository.DischargePlanRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DischargePlanService {

    private final DischargePlanRepository repository;
    private final PatientStayRepository patientStayRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final DischargePlanMapper mapper;

    public DischargePlanService(DischargePlanRepository repository,
                                PatientStayRepository patientStayRepository,
                                ApplicationEventPublisher eventPublisher,
                                DischargePlanMapper mapper) {
        this.repository = repository;
        this.patientStayRepository = patientStayRepository;
        this.eventPublisher = eventPublisher;
        this.mapper = mapper;
    }

//    @AuditLog(action = "DISCHARGE_PLAN_CREATE")
    @Transactional
    public DischargePlanResponseDTO createPlan(DischargePlanRequestDTO dto) {
        if (!patientStayRepository.existsById(dto.getStayID())) {
            throw new ResourceNotFoundException("PatientStay", dto.getStayID());
        }
        repository.findByStayID(dto.getStayID()).ifPresent(existing -> {
            throw new BusinessRuleViolationException(
                "A discharge plan already exists for Stay ID: " + dto.getStayID());
        });
        DischargePlan saved = repository.save(mapper.toEntity(dto));
        return mapper.toResponseDTO(saved);
    }

//    @AuditLog(action = "DISCHARGE_PLAN_READ_ALL")
    @Transactional(readOnly = true)
    public List<DischargePlanResponseDTO> getAllPlans() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponseDTO)
                .collect(Collectors.toList());
    }

//    @AuditLog(action = "DISCHARGE_PLAN_READ")
    @Transactional(readOnly = true)
    public DischargePlanResponseDTO getPlanById(Long id) {
        DischargePlan plan = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DischargePlan", id));
        return mapper.toResponseDTO(plan);
    }

//    @AuditLog(action = "DISCHARGE_PLAN_UPDATE")
    @Transactional
    public DischargePlanResponseDTO updatePlan(Long id, DischargePlanRequestDTO dto) {
        DischargePlan plan = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DischargePlan", id));

        // stayID is intentionally not updatable — a plan belongs to a stay permanently
        plan.setEdd(dto.getEdd());
        plan.setDisposition(dto.getDisposition());
        plan.setReadinessChecklistJSON(dto.getReadinessChecklistJSON());
        plan.setStatus(dto.getStatus());

        DischargePlan saved = repository.save(plan);

        if (DischargeStatus.READY == saved.getStatus()) {
            eventPublisher.publishEvent(new DischargeReadyEvent(
                this,
                saved.getDischargeID(),
                saved.getStayID(),
                dto.getUnitId(),
                List.of(UserRole.ROLE_CHARGE_NURSE, UserRole.ROLE_BED_MANAGER)
            ));
        }

        if (DischargeStatus.COMPLETED == saved.getStatus()) {
            eventPublisher.publishEvent(new DischargeCompletedEvent(
                this,
                saved.getStayID(),
                dto.getUnitId(),
                List.of(UserRole.ROLE_CHARGE_NURSE, UserRole.ROLE_BED_MANAGER)
            ));
        }

        return mapper.toResponseDTO(saved);
    }

//    @AuditLog(action = "DISCHARGE_PLAN_DELETE")
    @Transactional
    public void deletePlan(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("DischargePlan", id);
        }
        repository.deleteById(id);
    }

//    @AuditLog(action = "DISCHARGE_PLAN_DELETE_ALL")
    @Transactional
    public void deleteAllPlans() {
        repository.deleteAll();
    }
}
