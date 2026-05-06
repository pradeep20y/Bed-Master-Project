package com.bedmaster.module.module_6.service;

import com.bedmaster.module.module_2.entity.Bed;
import com.bedmaster.module.module_2.enums.BedStatus;
import com.bedmaster.module.module_2.repository.BedRepository;
import com.bedmaster.module.common.exceptions.NotFoundException;
import com.bedmaster.module.module_6.dto.*;
import com.bedmaster.module.module_6.entity.CleanRequest;
import com.bedmaster.module.module_6.enums.CleanStatus;
import com.bedmaster.module.module_6.repository.CleanRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Transactional
public class CleanRequestService {
    private final CleanRequestRepository cleanRepo;
    private final BedRepository bedRepo;
    private final Clock clock = Clock.systemUTC();

    public CleanRequestResponseDTO createCleanRequest(CreateCleanRequestDTO dto) {
        Bed bed = bedRepo.findById(dto.bedID()).orElseThrow(() -> new NotFoundException("Bed not found"));

        CleanRequest cr = CleanRequest.builder()
                .bedID(dto.bedID())
                .requestType(dto.requestType())
                .requestedBy(dto.requestedBy())
                .requestedDate(Instant.now(clock))
                .status(CleanStatus.Queued)
                .notes(dto.notes()).build();

        bed.setStatus(BedStatus.CLEANING);
        bedRepo.save(bed);
        return toDto(cleanRepo.save(cr));
    }

    public CleanRequestResponseDTO startClean(Long cleanID, StartCleanDTO dto) {
        CleanRequest cr = cleanRepo.findById(cleanID)
                .orElseThrow(() -> new NotFoundException("Clean request not found"));
        if (cr.getStatus() != CleanStatus.Queued) {
            throw new IllegalStateException("Clean request must be Queued to start, current status: " + cr.getStatus());
        }
        cr.setStatus(CleanStatus.InProgress);
        cr.setStartDate(Instant.now(clock));
        return toDto(cleanRepo.save(cr));
    }

    public CleanRequestResponseDTO completeClean(Long cleanID, CompleteCleanDTO dto) {
        CleanRequest cr = cleanRepo.findById(cleanID)
                .orElseThrow(() -> new NotFoundException("Clean request not found"));
        if (cr.getStatus() != CleanStatus.InProgress) {
            throw new IllegalStateException("Clean request must be InProgress to complete, current status: " + cr.getStatus());
        }
        cr.setStatus(CleanStatus.Completed);
        cr.setCompletedDate(Instant.now(clock));

        if (dto.notes() != null && !dto.notes().isBlank()) {
            cr.setNotes((cr.getNotes() == null ? "" : cr.getNotes() + " | ") + dto.notes());
        }

        Bed bed = bedRepo.findById(cr.getBedID())
                .orElseThrow(() -> new NotFoundException("Bed not found for clean request"));
        if (bed.getStatus() == BedStatus.CLEANING) {
            bed.setStatus(BedStatus.AVAILABLE);
            bedRepo.save(bed);
        }
        return toDto(cleanRepo.save(cr));
    }

    private CleanRequestResponseDTO toDto(CleanRequest cr) {
        return new CleanRequestResponseDTO(cr.getCleanID(), cr.getBedID(), cr.getRequestType(),
                cr.getRequestedBy(), cr.getRequestedDate(), cr.getStartDate(),
                cr.getCompletedDate(), cr.getStatus(), cr.getNotes());
    }
}