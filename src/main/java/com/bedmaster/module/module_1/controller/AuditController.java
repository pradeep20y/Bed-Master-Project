package com.bedmaster.module.module_1.controller;

import com.bedmaster.module.module_1.entity.AuditLog;
import com.bedmaster.module.module_1.service.AuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@Tag(name = "Audit Log", description = "Admin endpoints for inspecting system audit log entries.")
@RequestMapping("/admin")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @Operation(summary = "List all audit logs", description = "Returns every audit log entry recorded in the system. Restricted to administrators.")
    @GetMapping("/audit-logs")
    public ResponseEntity<List<AuditLog>> getAuditLogs() {
        return ResponseEntity.ok(auditService.getAllLogs());
    }
}
