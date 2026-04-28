package com.bedmaster.evs.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CompleteCleanDTO(
        @NotNull Long actorUserID,
        @Size(max = 1000) String notes
) {}