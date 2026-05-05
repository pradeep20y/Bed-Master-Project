package com.bedmaster.module.module_5.enums;

public enum UnitType {
    ICU,
    MED_SURG,
    STEP_DOWN,
    PEDS,
    OB,
    GENERAL;

    // converts Hari's enum values to your routing rule values
    public String toRoutingValue() {
        return switch (this) {
            case ICU       -> "ICU";
            case MED_SURG  -> "MedSurg";
            case STEP_DOWN -> "StepDown";
            case PEDS      -> "Pediatric";
            case OB        -> "Maternity";
            case GENERAL   -> "General";
        };
    }
}
