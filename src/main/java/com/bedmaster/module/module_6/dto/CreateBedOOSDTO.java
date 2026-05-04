package com.bedmaster.module.module_6.dto;

import com.bedmaster.module.module_6.enums.OOSReason;
import jakarta.validation.constraints.*;

public record CreateBedOOSDTO(
        @NotNull Long bedID,
        @NotNull OOSReason reason,
        @Size(max = 1000) String notes
) {}