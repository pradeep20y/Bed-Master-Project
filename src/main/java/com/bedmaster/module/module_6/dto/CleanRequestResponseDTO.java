
package com.bedmaster.module.module_6.dto;

import com.bedmaster.module.module_6.enums.CleanRequestType;
import com.bedmaster.module.module_6.enums.CleanStatus;

import java.time.Instant;

public record CleanRequestResponseDTO(
        Long cleanID,
        Long bedID,
        CleanRequestType requestType,
        Long requestedBy,
        Instant requestedDate,
        Instant startDate,
        Instant completedDate,
        CleanStatus status,
        String notes
) {}