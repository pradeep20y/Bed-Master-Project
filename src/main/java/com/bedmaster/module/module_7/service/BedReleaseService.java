// Wired to module_4: createRelease now validates the incoming stayID against PatientStayRepository
// up front (in addition to the existing DischargePlan-COMPLETED check), so a BedRelease can never
// be created for a non-existent PatientStay.
// Added: PatientStayRepository dependency (constructor-injected) and an existsById check at the top
// of createRelease that throws ResourceNotFoundException when the stay is missing.
package com.bedmaster.module.module_7.service;

import com.bedmaster.module.common.events.BedReleasedEvent;
import com.bedmaster.module.common.exceptions.ResourceNotFoundException;
import com.bedmaster.module.module_1.annotation.AuditLog;
import com.bedmaster.module.module_1.entity.UserRole;
import com.bedmaster.module.module_4.repository.PatientStayRepository;
import com.bedmaster.module.module_7.dto.BedReleaseRequestDTO;
import com.bedmaster.module.module_7.dto.BedReleaseResponseDTO;
import com.bedmaster.module.module_7.entity.BedRelease;
import com.bedmaster.module.module_7.entity.DischargePlan;
import com.bedmaster.module.module_7.enums.DischargeStatus;
import com.bedmaster.module.module_7.mapper.BedReleaseMapper;
import com.bedmaster.module.module_7.repository.BedReleaseRepository;
import com.bedmaster.module.module_7.repository.DischargePlanRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class BedReleaseService {

    private final BedReleaseRepository bedReleaseRepository;
    private final DischargePlanRepository dischargePlanRepository;
    private final PatientStayRepository patientStayRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final BedReleaseMapper mapper;

    public BedReleaseService(BedReleaseRepository bedReleaseRepository,
                             DischargePlanRepository dischargePlanRepository,
                             PatientStayRepository patientStayRepository,
                             ApplicationEventPublisher eventPublisher,
                             BedReleaseMapper mapper) {
        this.bedReleaseRepository = bedReleaseRepository;
        this.dischargePlanRepository = dischargePlanRepository;
        this.patientStayRepository = patientStayRepository;
        this.eventPublisher = eventPublisher;
        this.mapper = mapper;
    }

    @AuditLog(action = "BED_RELEASE_CREATE")
    @Transactional
    public BedReleaseResponseDTO createRelease(BedReleaseRequestDTO dto) {
        if (!patientStayRepository.existsById(dto.getStayID())) {
            throw new ResourceNotFoundException("PatientStay", dto.getStayID());
        }
        DischargePlan plan = dischargePlanRepository.findByStayID(dto.getStayID())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "DischargePlan for Stay ID " + dto.getStayID(), dto.getStayID()));

        if (DischargeStatus.COMPLETED != plan.getStatus()) {
            log.warn("BedRelease created for stay {} but discharge plan status is {} (not COMPLETED)",
                    dto.getStayID(), plan.getStatus());
        }

        if (bedReleaseRepository.findByStayID(dto.getStayID()).isPresent()) {
            log.warn("BedRelease already exists for stay {} — skipping duplicate", dto.getStayID());
            return mapper.toResponseDTO(bedReleaseRepository.findByStayID(dto.getStayID()).get());
        }

        BedRelease release = mapper.toEntity(dto);
        release.setReleasedDate(LocalDate.now());
        release.setEvsTriggered(true);

        BedRelease saved = bedReleaseRepository.save(release);

        eventPublisher.publishEvent(new BedReleasedEvent(
            this,
            saved.getStayID(),
            saved.getBedID(),
            dto.getUnitId(),
            List.of(UserRole.ROLE_EVS)
        ));

        return mapper.toResponseDTO(saved);
    }

//    @AuditLog(action = "BED_RELEASE_READ_ALL")
    @Transactional(readOnly = true)
    public List<BedReleaseResponseDTO> getAll() {
        return bedReleaseRepository.findAll()
                .stream()
                .map(mapper::toResponseDTO)
                .collect(Collectors.toList());
    }

//    @AuditLog(action = "BED_RELEASE_READ")
    @Transactional(readOnly = true)
    public BedReleaseResponseDTO getById(Long id) {
        BedRelease release = bedReleaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BedRelease", id));
        return mapper.toResponseDTO(release);
    }

    @AuditLog(action = "BED_RELEASE_DELETE")
    @Transactional
    public void delete(Long id) {
        if (!bedReleaseRepository.existsById(id)) {
            throw new ResourceNotFoundException("BedRelease", id);
        }
        bedReleaseRepository.deleteById(id);
    }
}
