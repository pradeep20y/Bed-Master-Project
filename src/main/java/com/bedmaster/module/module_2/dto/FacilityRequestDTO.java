package com.bedmaster.module.module_2.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Facility creation request")
public class FacilityRequestDTO {

    @NotBlank(message = "Facility name is required")
    @Schema(
            description = "Facility name",
            example = "City Hospital"
    )
    private String name;

    @NotBlank(message = "Campus is required")
    @Schema(
            description = "Campus or location",
            example = "Main Campus"
    )
    private String campus;

    @NotBlank(message = "Status is required")
    @Schema(
            description = "Facility status",
            example = "ACTIVE"
    )
    private String status;

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getCampus() {
        return campus;
    }
    public void setCampus(String campus) {
        this.campus = campus;
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
}
