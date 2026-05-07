package com.bedmaster.module.module_2.dto;

import java.util.List;

public class RoutingBedDTO {

    private Long bedId;
    private List<String> attributes;
    private String currentRoomPolicy;  // comes from Room.gender
    private String unitType;           // comes from Unit.specialty

    public RoutingBedDTO(Long bedId, List<String> attributes,
                         String currentRoomPolicy, String unitType) {
        this.bedId = bedId;
        this.attributes = attributes;
        this.currentRoomPolicy = currentRoomPolicy;
        this.unitType = unitType;
    }

    public Long getBedId() {
        return bedId;
    }

    public void setBedId(Long bedId) {
        this.bedId = bedId;
    }

    public List<String> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<String> attributes) {
        this.attributes = attributes;
    }

    public String getCurrentRoomPolicy() {
        return currentRoomPolicy;
    }

    public void setCurrentRoomPolicy(String currentRoomPolicy) {
        this.currentRoomPolicy = currentRoomPolicy;
    }

    public String getUnitType() {
        return unitType;
    }

    public void setUnitType(String unitType) {
        this.unitType = unitType;
    }
}