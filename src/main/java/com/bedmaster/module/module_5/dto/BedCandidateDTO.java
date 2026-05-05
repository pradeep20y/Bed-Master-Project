package com.bedmaster.module.module_5.dto;

import com.bedmaster.module.module_5.enums.RoomPolicy;
import com.bedmaster.module.module_5.enums.UnitType;
import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;
import java.util.List;

@Data
public class BedCandidateDTO {
    private Long bedId;
    private List<String> attributes;          // e.g. ["NegativePressure", "BariatricBed"]
    private RoomPolicy currentRoomPolicy;     // MALE / FEMALE / ANY
    @JsonAlias("bedType")
    private UnitType unitType;                // ICU / MED_SURG / PEDS / OB / STEP_DOWN / GENERAL
}