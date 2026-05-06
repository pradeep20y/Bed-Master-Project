package com.bedmaster.module.module_2.inventory.dto;

import java.util.List;

public class RoutingBedDTO {

    private Integer bedId;
    private List<String> attributes;
    private String currentRoomPolicy;  // comes from Room.gender
    private String unitType;           // comes from Unit.specialty

    public RoutingBedDTO(Integer bedId, List<String> attributes,
                         String currentRoomPolicy, String unitType) {
        this.bedId = bedId;
        this.attributes = attributes;
        this.currentRoomPolicy = currentRoomPolicy;
        this.unitType = unitType;
    }

    public Integer getBedId() {
        return bedId;
    }

    public void setBedId(Integer bedId) {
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