package com.bedmaster.module.module_5.enums;
/*IsolationFlag
* Represents the infection control / isolation requirement for a patient.*/

public enum IsolationFlag {
    AIRBORNE,//must have negative pressure
    DROPLET,//patient requires droplet precaution must have single room
    CONTACT,//patient requires contact precaution
    NONE
}
