package com.bedmaster.evs.service;

import com.bedmaster.bed.entity.Bed;
import com.bedmaster.bed.enums.BedStatus;
import com.bedmaster.bed.repository.BedRepository;
import com.bedmaster.common.exception.NotFoundException;
import com.bedmaster.evs.dto.*;
import com.bedmaster.evs.entity.*;
import com.bedmaster.evs.enums.*;
import com.bedmaster.evs.repository.*;
import lombok.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import static java.util.List.of;


// separate controller and service based on entity.
// resolving complex query method names for clarity.


@Service
@RequiredArgsConstructor
@Transactional
public class EvsService {
    private  final CleanRequestRepository cleanRepo;
    private final BedOOSRepository oosRepo;
    private  final BedRepository bedRepo;
    private  Clock clock = Clock.systemUTC();

    public CleanRequestResponseDTO createCleanRequest(CreateCleanRequestDTO dto) {
        Bed bed = bedRepo.findById(dto.bedID())
                .orElseThrow(() -> new NotFoundException("Bed not found"));

        // Basic validations for Phase-1
        if (bed.getStatus() == BedStatus.OOS) throw new IllegalStateException("Bed is OOS");
        if (bed.getStatus() == BedStatus.OCCUPIED) throw new IllegalStateException("Bed is occupied");

        boolean active = !cleanRepo
                .findByBedIDAndStatusIn(bed.getBedID(), of(CleanStatus.Queued, CleanStatus.InProgress))
                .isEmpty();
        if (active) throw new IllegalStateException("Active cleaning exists for this bed");

        CleanRequest cr = CleanRequest.builder()
                .bedID(dto.bedID())
                .requestType(dto.requestType())
                .requestedBy(dto.requestedBy())
                .requestedDate(Instant.now(clock))
                .status(CleanStatus.Queued)
                .notes(dto.notes())
                .build();
        CleanRequest saved = cleanRepo.save(cr);

        // Put bed into Cleaning state
        bed.setStatus(BedStatus.CLEANING);
        bedRepo.save(bed);

        return toDto(saved);
    }

    public CleanRequestResponseDTO startClean(Long cleanID, StartCleanDTO dto) {
        CleanRequest cr = cleanRepo.findById(cleanID)
                .orElseThrow(() -> new NotFoundException("Clean request not found"));
        if (cr.getStatus() != CleanStatus.Queued) throw new IllegalStateException("Only Queued can be started");

        cr.setStatus(CleanStatus.InProgress);
        cr.setStartDate(Instant.now(clock));
        return toDto(cleanRepo.save(cr));
    }

    public CleanRequestResponseDTO completeClean(Long cleanID, CompleteCleanDTO dto) {
        CleanRequest cr = cleanRepo.findById(cleanID)
                .orElseThrow(() -> new NotFoundException("Clean request not found"));
        if (cr.getStatus() != CleanStatus.InProgress) throw new IllegalStateException("Only InProgress can be completed");

        cr.setStatus(CleanStatus.Completed);
        cr.setCompletedDate(Instant.now(clock));
        if (dto.notes() != null && !dto.notes().isBlank()) {
            cr.setNotes((cr.getNotes() == null ? "" : cr.getNotes() + " | ") + dto.notes());
        }
        cleanRepo.save(cr);

        // Return bed to Available only if it is still in Cleaning
        Bed bed = bedRepo.findById(cr.getBedID()).orElseThrow();
        if (bed.getStatus() == BedStatus.CLEANING) {
            bed.setStatus(BedStatus.AVAILABLE);
            bedRepo.save(bed);
        }
        return toDto(cr);
    }

    public BedOOSResponseDTO createBedOOS(CreateBedOOSDTO dto) {
        Bed bed = bedRepo.findById(dto.bedID())
                .orElseThrow(() -> new NotFoundException("Bed not found"));

        oosRepo.findFirstByBedIDAndStatusOrderByStartDateDesc(bed.getBedID(), OOSStatus.Active)
                .ifPresent(o -> { throw new IllegalStateException("Active OOS exists"); });

        BedOOS oos = BedOOS.builder()
                .bedID(dto.bedID())
                .reason(dto.reason())
                .startDate(Instant.now(clock))
                .status(OOSStatus.Active)
                .notes(dto.notes())
                .build();

        BedOOS saved = oosRepo.save(oos);

        bed.setStatus(BedStatus.OOS);
        bedRepo.save(bed);

        return toDto(saved);
    }

    public BedOOSResponseDTO releaseBedOOS(Long oosID, ReleaseBedOOSDTO dto) {
        BedOOS oos = oosRepo.findById(oosID)
                .orElseThrow(() -> new NotFoundException("OOS record not found"));

        if (oos.getStatus() != OOSStatus.Active) throw new IllegalStateException("Only Active OOS can be released");

        oos.setStatus(OOSStatus.Released);
        oos.setEndDate(Instant.now(clock));
        if (dto.notes() != null && !dto.notes().isBlank()) {
            oos.setNotes((oos.getNotes() == null ? "" : oos.getNotes() + " | ") + dto.notes());
        }
        oosRepo.save(oos);

        Bed bed = bedRepo.findById(oos.getBedID()).orElseThrow();

        boolean hasActiveClean = !cleanRepo
                .findByBedIDAndStatusIn(bed.getBedID(), of(CleanStatus.Queued, CleanStatus.InProgress))
                .isEmpty();

        if (!hasActiveClean) {
            bed.setStatus(BedStatus.AVAILABLE);
            bedRepo.save(bed);
        }
        return toDto(oos);
    }

    private CleanRequestResponseDTO toDto(CleanRequest cr) {
        return new CleanRequestResponseDTO(
                cr.getCleanID(), cr.getBedID(), cr.getRequestType(), cr.getRequestedBy(),
                cr.getRequestedDate(), cr.getStartDate(), cr.getCompletedDate(),
                cr.getStatus(), cr.getNotes()
        );
    }

    private BedOOSResponseDTO toDto(BedOOS oos) {
        return new BedOOSResponseDTO(
                oos.getOosID(), oos.getBedID(), oos.getReason(),
                oos.getStartDate(), oos.getEndDate(), oos.getStatus(), oos.getNotes()
        );
    }
}