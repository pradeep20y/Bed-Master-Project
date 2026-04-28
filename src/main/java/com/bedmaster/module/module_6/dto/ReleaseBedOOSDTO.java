
package com.bedmaster.evs.dto;

import jakarta.validation.constraints.*;

public record ReleaseBedOOSDTO(
        @NotNull Long actorUserID,
        @Size(max = 1000) String notes
) {}
