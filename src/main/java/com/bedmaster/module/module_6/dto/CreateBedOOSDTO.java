package com.bedmaster.evs.dto;

import com.bedmaster.evs.enums.OOSReason;
import jakarta.validation.constraints.*;

public record CreateBedOOSDTO(
        @NotNull Long bedID,
        @NotNull OOSReason reason,
        @Size(max = 1000) String notes
) {}