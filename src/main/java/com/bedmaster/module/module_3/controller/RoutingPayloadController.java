package com.bedmaster.module.module_3.controller;

import com.bedmaster.module.module_3.DTO.RoutingPayloadResponse;
import com.bedmaster.module.module_3.Service.RoutingPayloadService;
import com.bedmaster.module.module_5.dto.FindSafeBedsResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class RoutingPayloadController {

    @Autowired
    RoutingPayloadService routingPayloadService;

    // GET /admission/{requestId}/routing-payload
    // Returns the routing payload built from an AdmissionRequest
    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER','CHARGE_NURSE')")
    @GetMapping("/admission/{requestId}/routing-payload")
    public ResponseEntity<RoutingPayloadResponse> getRoutingPayload(
            @PathVariable Long requestId) {
        RoutingPayloadResponse payload = routingPayloadService.buildRoutingPayload(requestId);
        return ResponseEntity.ok(payload);
    }

    // POST /admission/{requestId}/find-safe-beds
    // Fetches available beds from module_2, evaluates them via the module_5 routing engine,
    // and returns matched beds, rejected beds, and ward groupings
    @PreAuthorize("hasAnyRole('ADMIN','BED_MANAGER','CHARGE_NURSE')")
    @PostMapping("/admission/{requestId}/find-safe-beds")
    public ResponseEntity<FindSafeBedsResponse> findSafeBeds(
            @PathVariable Long requestId) {
        FindSafeBedsResponse result =
                routingPayloadService.findSafeBedsForRequest(requestId);
        return ResponseEntity.ok(result);
    }
}
