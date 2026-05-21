package com.bedmaster.module.module_8.controller;

import com.bedmaster.module.module_8.dto.OpsReportResponseDTO;
import com.bedmaster.module.module_8.enums.ReportScope;
import com.bedmaster.module.module_8.service.OpsReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ops/reports")
public class OpsReportController {

    private final OpsReportService opsReportService;

    public OpsReportController(OpsReportService opsReportService) {
        this.opsReportService = opsReportService;
    }

    // Returns the most recently saved report — the live dashboard endpoint.
    // The scheduler keeps this fresh every 5 minutes.
    @GetMapping("/latest")
    public ResponseEntity<OpsReportResponseDTO> getLatest() {
        return ResponseEntity.ok(opsReportService.getLatest());
    }

    // Returns all saved reports. Pass ?scope=FACILITY or ?scope=UNIT to filter.
    @GetMapping
    public ResponseEntity<List<OpsReportResponseDTO>> listReports(
            @RequestParam(required = false) ReportScope scope) {
        List<OpsReportResponseDTO> reports = scope == null
                ? opsReportService.listAll()
                : opsReportService.listByScope(scope);
        return ResponseEntity.ok(reports);
    }

    // Returns a single report by ID.
    @GetMapping("/{id}")
    public ResponseEntity<OpsReportResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(opsReportService.getById(id));
    }
}
