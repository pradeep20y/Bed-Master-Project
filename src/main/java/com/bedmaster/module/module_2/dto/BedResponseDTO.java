package com.bedmaster.module.module_2.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Bed response")
public class BedResponseDTO {

    @Schema(description = "Bed ID", example = "300")
    private Long bedId;

    @Schema(description = "Room ID this bed belongs to", example = "200")
    private Integer roomID;

    @Schema(description = "Bed number", example = "B-01")
    private String bedNumber;

    @Schema(description = "Bed type", example = "STANDARD")
    private String bedType;

    @Schema(description = "Bed status", example = "AVAILABLE")
    private String status;

    @Schema(
            description = "Enabled bed attributes only",
            example = "[\"TelemetryBed\"]"
    )
    private List<String> attributes;

    // ===== Getters & Setters =====

    public Long getBedId() {
        return bedId;
    }

    public void setBedId(Long bedId) {
        this.bedId = bedId;
    }

    public Integer getRoomID() {
        return roomID;
    }

    public void setRoomID(Integer roomID) {
        this.roomID = roomID;
    }

    public String getBedNumber() {
        return bedNumber;
    }

    public void setBedNumber(String bedNumber) {
        this.bedNumber = bedNumber;
    }

    public String getBedType() {
        return bedType;
    }

    public void setBedType(String bedType) {
        this.bedType = bedType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<String> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<String> attributes) {
        this.attributes = attributes;
    }
}