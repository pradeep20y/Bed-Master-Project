
package com.bedmaster.module.module_6.dto;

import jakarta.validation.constraints.*;

public record ReleaseBedOOSDTO(
        @NotNull Long actorUserID,
        @Size(max = 1000) String notes
) {}
