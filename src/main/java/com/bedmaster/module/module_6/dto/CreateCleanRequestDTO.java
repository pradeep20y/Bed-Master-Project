
package com.bedmaster.evs.dto;

import com.bedmaster.evs.enums.CleanRequestType;
import jakarta.validation.constraints.*;

public record CreateCleanRequestDTO(
        @NotNull Long bedID,
        @NotNull CleanRequestType requestType,
        @NotNull Long requestedBy,
        @Size(max = 1000) String notes
) {}