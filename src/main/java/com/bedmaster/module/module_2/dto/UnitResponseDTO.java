package com.bedmaster.module.module_2.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Unit response")
public class UnitResponseDTO {

    @Schema(description = "Unit ID", example = "100")
    private Long unitID;

    @Schema(description = "Facility ID", example = "10")
    private Long facilityID;

    @Schema(description = "Unit name", example = "ICU Unit A")
    private String name;

    @Schema(description = "Unit specialty", example = "ICU")
    private String specialty;

    @Schema(description = "Unit capacity", example = "20")
    private Integer capacity;

    @Schema(description = "Unit status", example = "ACTIVE")
    private String status;

    public Long getUnitID() {
        return unitID;
    }
    public void setUnitID(Long unitID) {
        this.unitID = unitID;
    }

    public Long getFacilityID() {
        return facilityID;
    }
    public void setFacilityID(Long facilityID) {
        this.facilityID = facilityID;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getSpecialty() {
        return specialty;
    }
    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public Integer getCapacity() {
        return capacity;
    }
    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
}