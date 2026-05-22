package com.bedmaster.module.module_5.controller;

import com.bedmaster.module.module_5.dto.BedMatchResponse;
import com.bedmaster.module.module_5.dto.FindSafeBedsResponse;
import com.bedmaster.module.module_5.dto.RoutingRequest;
import com.bedmaster.module.module_5.enums.DeviceFlag;
import com.bedmaster.module.module_5.enums.IsolationFlag;
import com.bedmaster.module.module_5.enums.LamaFlag;
import com.bedmaster.module.module_5.enums.RoomPolicy;
import com.bedmaster.module.module_5.enums.UnitType;
import com.bedmaster.module.module_5.service.RoutingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Routing - Smart Bed Matching", description = "Endpoints for evaluating beds against active routing rules to find safe placements for patients.")
@RestController
@RequestMapping("/api/v1/routing")
public class RoutingController {

    @Autowired
    private RoutingService routingService;

    /**
     * Returns all active routing rules as BedMatchResponse summaries.
     * Does NOT expose the RoutingRule entity directly.
     */
    @Operation(summary = "List active routing rules", description = "Returns all active routing rules as BedMatchResponse summaries, without exposing the underlying RoutingRule entity.")
    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER','CHARGE_NURSE')")
    @GetMapping("/rules")
    public ResponseEntity<List<BedMatchResponse>> getActiveRules() {
        List<BedMatchResponse> summaries = routingService.getAllActiveRules()
                .stream()
                .map(rule -> new BedMatchResponse(
                        null,
                        rule.getStatus(),
                        rule.getRuleType() + " (priority: " + rule.getPriority() + ")",
                        rule.getRuleType(),
                        rule.getPriority()
                ))
                .toList();
        return ResponseEntity.ok(summaries);
    }

    /**
     * Validates a single bed against all active routing rules for a given patient profile.
     * GET /api/v1/routing/check-safety?bedId=1&isolation=AIRBORNE&...
     */
    @Operation(summary = "Validate a bed against routing rules", description = "Checks whether a single bed satisfies all active routing rules for the given patient profile (isolation, device, age, attributes, etc.).")
    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER','CHARGE_NURSE')")
    @GetMapping("/check-safety")
    public ResponseEntity<BedMatchResponse> checkSafety(
            @RequestParam Long bedId,
            @RequestParam IsolationFlag isolation,
            @RequestParam(required = false, defaultValue = "NONE") DeviceFlag device,
            @RequestParam(required = false, defaultValue = "NONE") LamaFlag lama,
            @RequestParam(required = false) Integer age,
            @RequestParam List<String> attributes,
            @RequestParam String gender,
            @RequestParam RoomPolicy roomPolicy,
            @RequestParam(required = false) String speciality,
            @RequestParam UnitType bedUnit) {

        BedMatchResponse result = routingService.validateBedAssignment(
                routingService.getAllActiveRules(),
                bedId, isolation, device, lama, age,
                attributes, gender, roomPolicy.name(), speciality, bedUnit);

        return ResponseEntity.ok(result);
    }

    /**
     * Evaluates a list of candidate beds against all active routing rules for a patient.
     * Returns matched beds, rejected beds, and ward groupings.
     */
    @Operation(summary = "Find safe beds for a patient", description = "Evaluates a list of candidate beds against all active routing rules and returns matched beds, rejected beds, and ward groupings.")
    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER','CHARGE_NURSE')")
    @PostMapping("/find-safe-beds")
    public ResponseEntity<FindSafeBedsResponse> findSafeBeds(
            @RequestBody RoutingRequest request) {
        return ResponseEntity.ok(routingService.findSafeBeds(request));
    }
}
