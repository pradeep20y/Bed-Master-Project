package com.bedmaster.module.module_2.entity;

import com.bedmaster.module.module_2.enums.UnitSpecialty;
import com.bedmaster.module.module_2.enums.UnitStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Entity
@Table(name = "Unit")
public class Unit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long unitID;

    @NotNull(message = "FacilityID is required")
    private Long facilityID;

    @NotBlank(message = "Unit name cannot be empty")
    private String name;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Specialty is required")
    private UnitSpecialty specialty;

    @PositiveOrZero(message = "Capacity cannot be negative")
    private Integer capacity;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Status is required")
    private UnitStatus status;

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

    public UnitSpecialty getSpecialty() {
        return specialty;
    }

    public void setSpecialty(UnitSpecialty specialty) {
        this.specialty = specialty;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public UnitStatus getStatus() {
        return status;
    }

    public void setStatus(UnitStatus status) {
        this.status = status;
    }
}