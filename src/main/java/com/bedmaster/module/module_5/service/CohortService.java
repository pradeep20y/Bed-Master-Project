package com.bedmaster.module.module_5.service;

/**
 * CohortService
 *
 * Responsible for grouping matched (safe) beds into clinical cohorts
 * based on their physical attributes and unit type.
 *
 * Called by RoutingService.findSafeBeds() after validation is complete,
 * to produce the "wardGroupings" section in the API response.
 *
 * Note: A bed can appear in BOTH Isolation Cohort AND a unit cohort
 * (e.g., a negative pressure ICU bed appears in both "Isolation Cohort"
 * and "ICU / Step-down").
 */

import com.bedmaster.module.module_5.dto.BedCandidateRequest;
import com.bedmaster.module.module_5.dto.BedMatchResponse;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CohortService {
    /**
     * getClinicalGrouping()
     *
     * Groups only the MATCHED beds into clinical cohorts.
     * Skips any bed that was rejected by the routing engine.
     *
     * @param matchedBeds  beds that passed all routing rules
     * @param allBeds      original full list of candidate beds (needed for attributes/unitType)
     * @return LinkedHashMap of cohort name → List of bedIds (preserves insertion order)
     */

    public Map<String, Object> getClinicalGrouping(
            List<BedMatchResponse> matchedBeds,
            List<BedCandidateRequest> allBeds) {

        // Build a Set of matched bedIds for O(1) lookup during iteration
        Set<Long> matchedIds = matchedBeds.stream()
                .map(BedMatchResponse::getBedId)
                .collect(Collectors.toSet());

        // Separate lists for each clinical cohort
        List<Long> isolationCohort = new ArrayList<>();
        List<Long> icuCohort       = new ArrayList<>();
        List<Long> pedsCohort      = new ArrayList<>();
        List<Long> maternityCohort = new ArrayList<>();
        List<Long> generalCohort   = new ArrayList<>();

        for (BedCandidateRequest bed : allBeds) {
            // Skip rejected beds — only process matched ones
            if (!matchedIds.contains(bed.getBedId())) continue;

            // Normalize attributes to lowercase for case-insensitive comparison
            List<String> attrs = bed.getAttributes() == null ? new ArrayList<>()
                    : bed.getAttributes().stream().map(String::toLowerCase).toList();

            // Convert UnitType enum to routing string (e.g. PEDS → "pediatric")
            String unit = bed.getUnitType() != null
                    ? bed.getUnitType().toRoutingValue().toLowerCase()
                    : "general";

            // Isolation cohort: bed has physical isolation capability
            // A bed can be in BOTH isolation cohort AND a unit cohort
            if (attrs.contains("negativepressure") || attrs.contains("singleroom"))
                isolationCohort.add(bed.getBedId());

            // Unit-based cohort: mutually exclusive (each bed goes to exactly one)
            if (unit.contains("icu"))
                icuCohort.add(bed.getBedId());
            else if (unit.contains("pediatric"))
                pedsCohort.add(bed.getBedId());
            else if (unit.contains("maternity"))
                maternityCohort.add(bed.getBedId());
            else
                generalCohort.add(bed.getBedId()); // fallback for MedSurg, StepDown, General
        }

        // LinkedHashMap preserves insertion order in the JSON response
        Map<String, Object> groupings = new LinkedHashMap<>();
        groupings.put("Isolation Cohort", isolationCohort);
        groupings.put("ICU / Step-down",  icuCohort);
        groupings.put("Pediatrics",        pedsCohort);
        groupings.put("Maternity",         maternityCohort);
        groupings.put("General Ward",      generalCohort);
        return groupings;
    }
}
