package com.bedmaster.module.module_2.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Room creation request")
public class RoomRequestDTO {

    @NotNull(message = "Unit ID is required")
    @Schema(description = "Unit ID", example = "100")
    private Integer unitID;

    @NotBlank(message = "Room number is required")
    @Schema(description = "Room number", example = "R-101")
    private String roomNumber;

    @NotBlank(message = "Gender is required")
    @Schema(description = "Room gender allocation", example = "MALE")
    private String gender;

    @NotBlank(message = "Status is required")
    @Schema(description = "Room status", example = "AVAILABLE")
    private String status;
}
