package com.bedmaster.module.module_5.service;

import com.bedmaster.module.module_5.constants.RuleType;
import com.bedmaster.module.module_5.dto.BedCandidateDTO;
import com.bedmaster.module.module_5.dto.BedMatchResponse;
import com.bedmaster.module.module_5.dto.RoutingRequestDTO;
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

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CohortService cohortService;

    public List<RoutingRule> getAllActiveRules() {
        return routingRuleRepository.findByStatusOrderByPriorityDesc(RuleType.STATUS_ACTIVE);
    }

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

        // normalize bed attributes to lowercase
        List<String> bedAttrs = bedAttributes == null ? new ArrayList<>()
                : bedAttributes.stream().map(String::toLowerCase).toList();

        // convert enum unit type to routing rule value
        // e.g. MED_SURG → MedSurg, PEDS → Pediatric, OB → Maternity
        String bedUnitType = unitType != null ? unitType.toRoutingValue() : "General";

        // normalize room policy to string
        String roomPolicyStr = roomPolicy != null ? roomPolicy.toUpperCase() : "ANY";

        for (RoutingRule rule : activeRules) {
            try {
                JsonNode json = objectMapper.readTree(rule.getExpressionJson());
                String type  = rule.getRuleType();
                int priority = rule.getPriority();

                // --- Device Rule ---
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
                if (RuleType.AGE.equalsIgnoreCase(type) && patientAge != null) {
                    String requiredUnit = json.get("requiredUnit").asText();
                    int minAge = json.has("minAge") ? json.get("minAge").asInt() : 0;
                    int maxAge = json.has("maxAge") ? json.get("maxAge").asInt() : Integer.MAX_VALUE;

                    if (patientAge >= minAge && patientAge <= maxAge) {
                        if ("Adult".equalsIgnoreCase(requiredUnit)
                                && bedUnitType.equalsIgnoreCase("Pediatric")) {
                            return new BedMatchResponse(bedId, RuleType.STATUS_REJECTED,
                                    "Age conflict: adult patient (age " + patientAge
                                            + ") cannot be in Pediatric unit",
                                    type, priority);
                        }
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
                return new BedMatchResponse(bedId, RuleType.STATUS_ERROR,
                        "Could not read rule — check expressionJson for: " + rule.getRuleType(),
                        "System", 0);
            }
        }

        return new BedMatchResponse(bedId, RuleType.STATUS_MATCHED,
                "Bed is clinically safe for this patient.", "None", 0);
    }

    public Map<String, Object> findSafeBeds(RoutingRequestDTO request) {

        List<RoutingRule> activeRules = getAllActiveRules();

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
                        bed.getCurrentRoomPolicy() != null
                                ? bed.getCurrentRoomPolicy().name() : "ANY",
                        request.getRequestedSpeciality(),
                        bed.getUnitType()
                )).toList();

        List<BedMatchResponse> matchedBeds = allResults.stream()
                .filter(r -> RuleType.STATUS_MATCHED.equals(r.getStatus())).toList();
        List<BedMatchResponse> rejectedBeds = allResults.stream()
                .filter(r -> RuleType.STATUS_REJECTED.equals(r.getStatus())).toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status",         "Process Completed");
        response.put("safeBedsCount",  matchedBeds.size());
        response.put("wardGroupings",  cohortService.getClinicalGrouping(
                matchedBeds, request.getAvailableBeds()));
        response.put("safeBeds",       matchedBeds);
        response.put("rejectionAudit", rejectedBeds);
        return response;
    }
}