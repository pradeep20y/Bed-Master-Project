package com.bedmaster.module.module_3.controller;

import com.bedmaster.module.module_3.DTO.RoutingRequestDTO;
import com.bedmaster.module.module_3.Service.RoutingPayloadService;
import com.bedmaster.module.module_5.dto.BedCandidateDTO;   // ← NEW import
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class RoutingPayloadController {

    @Autowired
    RoutingPayloadService routingPayloadService;

    // ── EXISTING: returns routing payload for Lavanya to consume ──────
    @GetMapping("/admission/{requestId}/routing-payload")
    public ResponseEntity<RoutingRequestDTO> getRoutingPayload(
            @PathVariable Long requestId) {
        RoutingRequestDTO payload = routingPayloadService.buildRoutingPayload(requestId);
        return ResponseEntity.ok(payload);
    }

    // ── NEW: integration endpoint ─────────────────────────────────────
    // Your module reads AdmissionRequest by requestId
    // Caller provides the list of available beds
    // Result: Lavanya's routing engine evaluates each bed and returns
    //         matched beds, rejected beds, and ward groupings
    //
    // POST /admission/{requestId}/find-safe-beds
    @PostMapping("/admission/{requestId}/find-safe-beds")
    public ResponseEntity<Map<String, Object>> findSafeBeds(
            @PathVariable Long requestId,
            @RequestBody List<BedCandidateDTO> availableBeds) {

        Map<String, Object> result =
                routingPayloadService.findSafeBedsForRequest(requestId, availableBeds);
        return ResponseEntity.ok(result);
    }
    // ──────────────────────────────────────────────────────────────────
}