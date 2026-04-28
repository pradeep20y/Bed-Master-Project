
package com.bedmaster.evs.dto;

import com.bedmaster.evs.enums.CleanRequestType;
import com.bedmaster.evs.enums.CleanStatus;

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