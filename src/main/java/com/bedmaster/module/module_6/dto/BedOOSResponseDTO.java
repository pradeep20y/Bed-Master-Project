package com.bedmaster.module.module_6.dto;

import com.bedmaster.module.module_6.enums.OOSReason;
import com.bedmaster.module.module_6.enums.OOSStatus;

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

