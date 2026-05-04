
package com.bedmaster.module.module_6.dto;

import com.bedmaster.module.module_6.enums.CleanRequestType;
import jakarta.validation.constraints.*;

public record CreateCleanRequestDTO(
        @NotNull Long bedID,
        @NotNull CleanRequestType requestType,
        @NotNull Long requestedBy,
        @Size(max = 1000) String notes
) {}