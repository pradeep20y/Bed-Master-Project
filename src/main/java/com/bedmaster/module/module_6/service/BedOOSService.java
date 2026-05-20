package com.bedmaster.module.module_6.service;

import com.bedmaster.module.common.events.BedOOSEvent;
import com.bedmaster.module.module_1.annotation.AuditLog;
import com.bedmaster.module.module_1.entity.UserRole;
import com.bedmaster.module.module_2.entity.Bed;
import com.bedmaster.module.module_2.entity.Room;
import com.bedmaster.module.module_2.enums.BedStatus;
import com.bedmaster.module.module_2.repository.BedRepository;
import com.bedmaster.module.module_2.repository.RoomRepository;
import com.bedmaster.module.common.exceptions.NotFoundException;
import com.bedmaster.module.module_6.dto.*;
import com.bedmaster.module.module_6.entity.BedOOS;
import com.bedmaster.module.module_6.enums.CleanStatus;
import com.bedmaster.module.module_6.enums.OOSStatus;
import com.bedmaster.module.module_6.repository.BedOOSRepository;
import com.bedmaster.module.module_6.repository.CleanRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BedOOSService {
    private final BedOOSRepository oosRepo;
    private final BedRepository bedRepo;
    private final RoomRepository roomRepo;
    private final CleanRequestRepository cleanRepo;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock = Clock.systemUTC();

    @Transactional(readOnly = true)
    public List<BedOOSResponseDTO> getAllActiveOOS() {
        return oosRepo.findAll().stream()
                .filter(o -> o.getStatus() == OOSStatus.Active)
                .map(this::toDto)
                .toList();
    }

    @AuditLog(action = "CREATE_BED_OOS")
    public BedOOSResponseDTO createBedOOS(CreateBedOOSDTO dto) {
        Bed bed = bedRepo.findById(dto.bedID())
                .orElseThrow(() -> new NotFoundException("Bed not found: " + dto.bedID()));

        boolean alreadyOOS = oosRepo.findLatestByStatus(dto.bedID(), OOSStatus.Active).isPresent();
        if (alreadyOOS) {
            throw new IllegalStateException("Bed " + dto.bedID() + " already has an active OOS record");
        }

        boolean cleaningPending = !cleanRepo.findByBedIDAndStatusIn(dto.bedID(),
                List.of(CleanStatus.Queued, CleanStatus.InProgress)).isEmpty();
        if (cleaningPending) {
            throw new IllegalStateException("Bed " + dto.bedID() + " has a pending clean request; resolve it before marking OOS");
        }

        BedOOS oos = BedOOS.builder()
                .bedID(dto.bedID())
                .reason(dto.reason())
                .startDate(Instant.now(clock))
                .status(OOSStatus.Active)
                .notes(dto.notes()).build();

        bed.setStatus(BedStatus.OOS);
        bedRepo.save(bed);
        BedOOS saved = oosRepo.save(oos);

        // Notify Bed Manager: a bed has been pulled out of service
        Room room = roomRepo.findById(bed.getRoomID())
                .orElseThrow(() -> new NotFoundException("Room not found for bed: " + bed.getBedID()));
        eventPublisher.publishEvent(new BedOOSEvent(
                this,
                bed.getBedID(),
                room.getUnitID().longValue(),
                BedOOSEvent.EventType.CREATED,
                saved.getReason().name(),
                java.util.List.of(UserRole.ROLE_BED_MANAGER)
        ));

        return toDto(saved);
    }

    @AuditLog(action = "RELEASE_BED_OOS")
    public BedOOSResponseDTO releaseBedOOS(Long oosID, ReleaseBedOOSDTO dto) {
        BedOOS oos = oosRepo.findById(oosID)
                .orElseThrow(() -> new NotFoundException("OOS record not found: " + oosID));
        oos.setStatus(OOSStatus.Released);
        oos.setEndDate(Instant.now(clock));

        if (dto.notes() != null && !dto.notes().isBlank()) {
            oos.setNotes((oos.getNotes() == null ? "" : oos.getNotes() + " | ") + dto.notes());
        }

        Bed bed = bedRepo.findById(oos.getBedID())
                .orElseThrow(() -> new NotFoundException("Bed not found: " + oos.getBedID()));
        boolean cleaningPending = !cleanRepo.findByBedIDAndStatusIn(bed.getBedID(),
                List.of(CleanStatus.Queued, CleanStatus.InProgress)).isEmpty();

        if (!cleaningPending) {
            bed.setStatus(BedStatus.AVAILABLE);
            bedRepo.save(bed);
        }
        BedOOS saved = oosRepo.save(oos);

        // Notify Bed Manager + Charge Nurse: bed is back in service
        Room room = roomRepo.findById(bed.getRoomID())
                .orElseThrow(() -> new NotFoundException("Room not found for bed: " + bed.getBedID()));
        eventPublisher.publishEvent(new BedOOSEvent(
                this,
                bed.getBedID(),
                room.getUnitID().longValue(),
                BedOOSEvent.EventType.RELEASED,
                saved.getReason().name(),
                java.util.List.of(UserRole.ROLE_BED_MANAGER, UserRole.ROLE_CHARGE_NURSE)
        ));

        return toDto(saved);
    }

    private BedOOSResponseDTO toDto(BedOOS oos) {
        return new BedOOSResponseDTO(oos.getOosID(), oos.getBedID(), oos.getReason(),
                oos.getStartDate(), oos.getEndDate(), oos.getStatus(), oos.getNotes());
    }
}