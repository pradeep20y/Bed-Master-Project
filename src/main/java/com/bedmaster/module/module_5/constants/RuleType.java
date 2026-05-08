package com.bedmaster.module.module_5.constants;

/*
 Rule Type

 Isolation, Specialty, Routing rules

 */


public class RuleType {

    //--------------Rule type identifiers----------------
    //these match the "ruleType" column values stored in routing_rule table

    /*isolation rules : checks if the bed supports the patient's isolation need
     (e.g Airborne requires negative pressure room)*/
    public static final String ISOLATION = "Isolation";

    /*Specialty rule : check if the bed's unit matches the requested specialty
     (e.g., patient needing ICU must be placed in an ICU unit)*/
    public static final String SPECIALTY = "Specialty";

    /* Gender rules: enforce same-gender room policy
      (e.g., MALE patient cannot be placed in a FEMALE room) */
    public static final String GENDER    = "Gender";

    /* Device rules: checks if the bed has required medical equipment
     *  (e.g., BARIATRIC patient needs a bariatric bed attribute) */
    public static final String DEVICE    = "Device";

    /* Age rules: ensures the patient is placed in an age-appropriate unit
      (e.g., patient aged 0-17 must go to Pediatric unit) */
    public static final String AGE       = "Age";

    /* LAMA (Left Against Medical Advice) rules: restricts LAMA patients
       to monitored units only (ICU, StepDown, MedSurg) */
    public static final String LAMA      = "Lama";

    // ── Routing Evaluation Status Values ─────────────────────────────────────
    // These are returned in BedMatchResponse.status after the routing engine
    // evaluates a bed against all active rules.
    public static final String STATUS_ACTIVE   = "active";  //rules that are currently enabled
    public static final String STATUS_MATCHED  = "MATCHED"; //returned when bed passed all routing rules for given patient
    public static final String STATUS_REJECTED = "REJECTED";    //returned when bed fails at least one routing rule
    public static final String STATUS_ERROR    = "ERROR";   //returned when a rule's expressionJson cannot be parsed
}