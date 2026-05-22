package com.bedmaster.module.module_8.controller;

import com.bedmaster.module.module_8.dto.OpsReportResponseDTO;
import com.bedmaster.module.module_8.enums.ReportScope;
import com.bedmaster.module.module_8.service.OpsReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Operations - KPI Reports", description = "Endpoints for retrieving operational KPI reports generated and refreshed by the ops scheduler.")
@RestController
@RequestMapping("/ops/reports")
public class OpsReportController {

    private final OpsReportService opsReportService;

    public OpsReportController(OpsReportService opsReportService) {
        this.opsReportService = opsReportService;
    }

    // Returns the most recently saved report — the live dashboard endpoint.
    // The scheduler keeps this fresh every 5 minutes.
    @Operation(summary = "Get latest ops report", description = "Returns the most recently saved KPI report. Drives the live dashboard and is refreshed by the scheduler every 5 minutes.")
    @GetMapping("/latest")
    public ResponseEntity<OpsReportResponseDTO> getLatest() {
        return ResponseEntity.ok(opsReportService.getLatest());
    }

    // Returns all saved reports. Pass ?scope=FACILITY or ?scope=UNIT to filter.
    @Operation(summary = "List ops reports", description = "Returns all saved KPI reports. Optionally filter by scope (FACILITY or UNIT) via the scope query parameter.")
    @GetMapping
    public ResponseEntity<List<OpsReportResponseDTO>> listReports(
            @RequestParam(required = false) ReportScope scope) {
        List<OpsReportResponseDTO> reports = scope == null
                ? opsReportService.listAll()
                : opsReportService.listByScope(scope);
        return ResponseEntity.ok(reports);
    }

    // Returns a single report by ID.
    @Operation(summary = "Get ops report by ID", description = "Retrieves a single saved KPI report by its unique identifier.")
    @GetMapping("/{id}")
    public ResponseEntity<OpsReportResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(opsReportService.getById(id));
    }
}
