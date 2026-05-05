package com.bedmaster.module.module_6.service;

import com.bedmaster.module.module_2.entity.Bed;
import com.bedmaster.module.module_2.enums.BedStatus;
import com.bedmaster.module.module_2.repository.BedRepository;
import com.bedmaster.common.exception.NotFoundException;
import com.bedmaster.module.module_6.dto.*;
import com.bedmaster.module.module_6.entity.BedOOS;
import com.bedmaster.module.module_6.enums.CleanStatus;
import com.bedmaster.module.module_6.enums.OOSStatus;
import com.bedmaster.module.module_6.repository.BedOOSRepository;
import com.bedmaster.module.module_6.repository.CleanRequestRepository;
import lombok.RequiredArgsConstructor;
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
    private final CleanRequestRepository cleanRepo;
    private final Clock clock = Clock.systemUTC();

    public BedOOSResponseDTO createBedOOS(CreateBedOOSDTO dto) {
        Bed bed = bedRepo.findById(dto.bedID()).orElseThrow();

        BedOOS oos = BedOOS.builder()
                .bedID(dto.bedID())
                .reason(dto.reason())
                .startDate(Instant.now(clock))
                .status(OOSStatus.Active)
                .notes(dto.notes()).build();

        bed.setStatus(BedStatus.OOS);
        bedRepo.save(bed);
        return toDto(oosRepo.save(oos));
    }

    public BedOOSResponseDTO releaseBedOOS(Long oosID, ReleaseBedOOSDTO dto) {
        BedOOS oos = oosRepo.findById(oosID).orElseThrow();
        oos.setStatus(OOSStatus.Released);
        oos.setEndDate(Instant.now(clock));

        Bed bed = bedRepo.findById(oos.getBedID()).orElseThrow();
        boolean cleaningPending = !cleanRepo.findByBedIDAndStatusIn(bed.getBedID(),
                List.of(CleanStatus.Queued, CleanStatus.InProgress)).isEmpty();

        if (!cleaningPending) {
            bed.setStatus(BedStatus.AVAILABLE);
            bedRepo.save(bed);
        }
        return toDto(oosRepo.save(oos));
    }

    private BedOOSResponseDTO toDto(BedOOS oos) {
        return new BedOOSResponseDTO(oos.getOosID(), oos.getBedID(), oos.getReason(),
                oos.getStartDate(), oos.getEndDate(), oos.getStatus(), oos.getNotes());
    }
}