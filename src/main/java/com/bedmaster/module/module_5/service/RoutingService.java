package com.bedmaster.module.module_5.service;

/**
 * RoutingService
 *
 * The core engine of Module 5. Evaluates candidate beds against all active
 * routing rules to determine if a bed is clinically safe for a given patient.
 *
 * Two main operations:
 *   1. validateBedAssignment() — evaluates a SINGLE bed against all rules
 *   2. findSafeBeds()          — evaluates MULTIPLE beds and returns grouped results
 */


import com.bedmaster.module.module_5.constants.RuleType;
import com.bedmaster.module.module_5.dto.BedCandidateRequest;
import com.bedmaster.module.module_5.dto.BedMatchResponse;
import com.bedmaster.module.module_5.dto.FindSafeBedsResponse;
import com.bedmaster.module.module_5.dto.RoutingRequest;
import com.bedmaster.module.module_5.entities.RoutingRule;
import com.bedmaster.module.module_5.enums.DeviceFlag;
import com.bedmaster.module.module_5.enums.IsolationFlag;
import com.bedmaster.module.module_5.enums.LamaFlag;
import com.bedmaster.module.module_5.enums.UnitType;
import com.bedmaster.module.module_5.repository.RoutingRuleRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RoutingService {

    @Autowired
    private RoutingRuleRepository routingRuleRepository;

    // Jackson ObjectMapper — used to parse expressionJson from each RoutingRule
    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CohortService cohortService;

    /**
     * Fetches all rules with status="active" from DB, ordered by priority DESC.
     * Higher priority rules are evaluated first (e.g., Device=11 before LAMA=6).
     */
    public List<RoutingRule> getAllActiveRules() {
        return routingRuleRepository.findByStatusOrderByPriorityDesc(RuleType.STATUS_ACTIVE);
    }

/**
 * validateBedAssignment()
 *
 * Iterates through all active routing rules one by one.
 * At the FIRST rule violation → immediately returns REJECTED with reason.
 * If NO rule is violated → returns MATCHED.
 */
    public BedMatchResponse validateBedAssignment(
            List<RoutingRule> activeRules,
            Long bedId,
            IsolationFlag isolationFlag,
            DeviceFlag deviceFlag,
            LamaFlag lamaFlag,
            Integer patientAge,
            List<String> bedAttributes,
            String patientGender,
            String roomPolicy,
            String requestedSpeciality,
            UnitType unitType) {

        // Normalize bed attributes to lowercase for case-insensitive comparison
        List<String> bedAttrs = bedAttributes == null ? new ArrayList<>()
                : bedAttributes.stream().map(String::toLowerCase).toList();

        // Convert UnitType enum → routing string (e.g. PEDS → "Pediatric")
        String bedUnitType = unitType != null ? unitType.toRoutingValue() : "General";
        String roomPolicyStr = roomPolicy != null ? roomPolicy.toUpperCase() : "ANY";

        for (RoutingRule rule : activeRules) {
            try {
                // Parse the rule's JSON condition from DB into a traversable tree
                JsonNode json = objectMapper.readTree(rule.getExpressionJson());
                String type  = rule.getRuleType();
                int priority = rule.getPriority();

                // --- Device Rule ---
                // If patient needs a device (e.g. BARIATRIC) but bed is missing
                // the required attribute (e.g. "bariatricbed") → REJECT
                if (RuleType.DEVICE.equalsIgnoreCase(type)) {
                    String ruleFlag = json.get("flag").asText();
                    String required = json.get("required").asText().toLowerCase();
                    if (ruleFlag.equalsIgnoreCase(deviceFlag.name())
                            && !bedAttrs.contains(required)) {
                        return new BedMatchResponse(bedId, RuleType.STATUS_REJECTED,
                                "Device requirement not met: bed is missing [" + required + "]",
                                type, priority);
                    }
                }

                // --- Isolation Rule ---
                // If patient needs isolation (e.g. AIRBORNE) but bed is missing
                // the required attribute (e.g. "negativepressure") → REJECT
                if (RuleType.ISOLATION.equalsIgnoreCase(type)) {
                    String ruleFlag = json.get("flag").asText();
                    String required = json.get("required").asText().toLowerCase();
                    if (ruleFlag.equalsIgnoreCase(isolationFlag.name())
                            && !bedAttrs.contains(required)) {
                        return new BedMatchResponse(bedId, RuleType.STATUS_REJECTED,
                                "Isolation requirement not met: bed is missing [" + required + "]",
                                type, priority);
                    }
                }

                // --- Specialty Rule ---
                // If patient needs a specific specialty (e.g. ICU) but the bed's
                // unit does not match → REJECT
                if (RuleType.SPECIALTY.equalsIgnoreCase(type) && requestedSpeciality != null) {
                    String requiredUnit = json.get("unit").asText();
                    if (requestedSpeciality.equalsIgnoreCase(requiredUnit)
                            && !bedUnitType.equalsIgnoreCase(requiredUnit)) {
                        return new BedMatchResponse(bedId, RuleType.STATUS_REJECTED,
                                "Specialty mismatch: patient needs [" + requiredUnit
                                        + "] but bed is in [" + bedUnitType + "]",
                                type, priority);
                    }
                }

                // --- Age Rule ---
                // Checks if patient's age falls in a rule's range, then validates
                // the bed's unit matches the age-required unit.
                // Special case: adult patients must NOT be placed in Pediatric units.
                if (RuleType.AGE.equalsIgnoreCase(type) && patientAge != null) {
                    String requiredUnit = json.get("requiredUnit").asText();
                    // Default minAge=0, maxAge=MAX if not specified in JSON
                    int minAge = json.has("minAge") ? json.get("minAge").asInt() : 0;
                    int maxAge = json.has("maxAge") ? json.get("maxAge").asInt() : Integer.MAX_VALUE;

                    if (patientAge >= minAge && patientAge <= maxAge) {
                        // Adult patient cannot be placed in Pediatric unit
                        if ("Adult".equalsIgnoreCase(requiredUnit)
                                && bedUnitType.equalsIgnoreCase("Pediatric")) {
                            return new BedMatchResponse(bedId, RuleType.STATUS_REJECTED,
                                    "Age conflict: adult patient (age " + patientAge
                                            + ") cannot be in Pediatric unit",
                                    type, priority);
                        }
                        // Pediatric patient must be in Pediatric unit
                        if (!"Adult".equalsIgnoreCase(requiredUnit)
                                && !bedUnitType.equalsIgnoreCase(requiredUnit)) {
                            return new BedMatchResponse(bedId, RuleType.STATUS_REJECTED,
                                    "Age conflict: patient aged " + patientAge
                                            + " must be in [" + requiredUnit
                                            + "] but bed is in [" + bedUnitType + "]",
                                    type, priority);
                        }
                    }
                }

                // --- LAMA Rule ---
                // LAMA patients can only be in monitored units (ICU, StepDown, MedSurg).
                // Extracts allowedUnits array from JSON and checks if bed's unit is in it.
                if (RuleType.LAMA.equalsIgnoreCase(type)
                        && LamaFlag.LAMA.equals(lamaFlag)) {
                    List<String> allowedUnits = new ArrayList<>();
                    json.get("allowedUnits").forEach(u -> allowedUnits.add(u.asText().toLowerCase()));
                    if (!allowedUnits.contains(bedUnitType.toLowerCase())) {
                        return new BedMatchResponse(bedId, RuleType.STATUS_REJECTED,
                                "LAMA restriction: [" + bedUnitType
                                        + "] is not allowed. Allowed: " + allowedUnits,
                                type, priority);
                    }
                }

                // --- Gender Rule ---
                // Rejects if room has a gender policy (MALE/FEMALE) that doesn't
                // match the patient's gender. Rooms with "ANY" policy always pass.
                if (RuleType.GENDER.equalsIgnoreCase(type)) {
                    String policy = json.get("policy").asText();
                    if ("SameGenderOnly".equalsIgnoreCase(policy)
                            && !"ANY".equalsIgnoreCase(roomPolicyStr)
                            && !roomPolicyStr.equalsIgnoreCase(patientGender)) {
                        return new BedMatchResponse(bedId, RuleType.STATUS_REJECTED,
                                "Gender conflict: room policy is [" + roomPolicyStr
                                        + "] but patient is [" + patientGender + "]",
                                type, priority);
                    }
                }

            } catch (Exception e) {
                // If expressionJson is malformed/unreadable → return ERROR status
                // This prevents one bad rule from crashing the entire routing engine
                return new BedMatchResponse(bedId, RuleType.STATUS_ERROR,
                        "Could not read rule — check expressionJson for: " + rule.getRuleType(),
                        "System", 0);
            }
        }

        // All rules passed → bed is safe for this patient
        return new BedMatchResponse(bedId, RuleType.STATUS_MATCHED,
                "Bed is clinically safe for this patient.", "None", 0);
    }


/**
 * findSafeBeds()
 *
 * Evaluates ALL candidate beds in the request against routing rules.
 * Uses Java Streams to run validateBedAssignment() on each bed in parallel-style.
 * Splits results into matched and rejected lists, then delegates to
 * CohortService for clinical ward groupings.
 *
 * @param request RoutingRequest containing patient profile + list of candidate beds
 * @return FindSafeBedsResponse with safe beds, rejection audit, and ward groupings
 */
    public FindSafeBedsResponse findSafeBeds(RoutingRequest request) {

        List<RoutingRule> activeRules = getAllActiveRules();

        // Run validateBedAssignment() for every candidate bed using Stream.map()
        List<BedMatchResponse> allResults = request.getAvailableBeds().stream()
                .map(bed -> validateBedAssignment(
                        activeRules,
                        bed.getBedId(),
                        request.getIsolationFlag(),
                        request.getDeviceFlag(),
                        request.getLamaFlag(),
                        request.getPatientAge(),
                        bed.getAttributes(),
                        request.getPatientGender(),
                        // If bed has no room policy set, default to "ANY"
                        bed.getCurrentRoomPolicy() != null
                                ? bed.getCurrentRoomPolicy().name() : "ANY",
                        request.getRequestedSpeciality(),
                        bed.getUnitType()
                )).toList();

        // Split results into matched and rejected lists
        List<BedMatchResponse> matchedBeds = allResults.stream()
                .filter(r -> RuleType.STATUS_MATCHED.equals(r.getStatus())).toList();
        List<BedMatchResponse> rejectedBeds = allResults.stream()
                .filter(r -> RuleType.STATUS_REJECTED.equals(r.getStatus())).toList();

        return new FindSafeBedsResponse(
                "Process Completed",
                matchedBeds.size(),
                // Group matched beds into clinical cohorts (ICU, Isolation, Peds, etc.)
                cohortService.getClinicalGrouping(matchedBeds, request.getAvailableBeds()),
                matchedBeds,
                rejectedBeds // Full rejection audit trail with reason per bed
        );
    }
}
