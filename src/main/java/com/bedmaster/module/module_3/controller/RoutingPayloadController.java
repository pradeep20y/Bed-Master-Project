package com.bedmaster.module.module_3.controller;


import com.bedmaster.module.module_3.DTO.RoutingRequestDTO;
import com.bedmaster.module.module_3.Service.RoutingPayloadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RoutingPayloadController {
    @Autowired
    RoutingPayloadService routingPayloadService;

    // Lavanya's module calls: GET /admission/{requestId}/routing-payload
    // Returns the assembled RoutingRequestDTO
    // Global exception handler covers the 404 if requestId doesn't exist
    @GetMapping("/admission/{requestId}/routing-payload")
    public ResponseEntity<RoutingRequestDTO> getRoutingPayload(@PathVariable Long requestId) {
        RoutingRequestDTO payload = routingPayloadService.buildRoutingPayload(requestId);
        return ResponseEntity.ok(payload);
    }
}
