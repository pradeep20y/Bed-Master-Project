package com.bedmaster.module.module_5.enums;
/* Device flag
* Represents the special medical equip
*
* How it maps to bed attributes:
 *   BARIATRIC  → bed must have "bariatricbed"   in its attributes
 *   TELEMETRY  → bed must have "telemetrybed"   in its attributes
 *   CRIB       → bed must have "pediatriccrib"  in its attributes
 *   VENTILATOR → bed must have "ventilator"     in its attributes
 *   NONE       → no device requirement, any bed is acceptable
* */
public enum DeviceFlag {
    BARIATRIC,//patient requires a bariatric bed (heavy-duty)
    TELEMETRY,//patient requires continuous cardiac telemetry monitoring
    CRIB,//infant
    VENTILATOR,
    NONE//no special device requirement
}
