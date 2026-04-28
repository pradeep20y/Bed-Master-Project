package com.bedmaster.evs.dto;

import com.bedmaster.evs.enums.OOSReason;
import com.bedmaster.evs.enums.OOSStatus;

import java.time.Instant;

public record BedOOSResponseDTO(
        Long oosID,
        Long bedID,
        OOSReason reason,
        Instant startDate,
        Instant endDate,
        OOSStatus status,
        String notes
) {}