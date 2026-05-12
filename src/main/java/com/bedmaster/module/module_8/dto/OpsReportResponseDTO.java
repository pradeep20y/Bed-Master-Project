package com.bedmaster.module.module_8.dto;

import com.bedmaster.module.module_8.enums.ReportScope;

import java.time.Instant;
import java.util.Map;

public class OpsReportResponseDTO {

    private Long reportID;
    private ReportScope scope;
    private Long scopeRefId;
    private Instant generatedDate;
    private Map<String, Double> metrics;

    public OpsReportResponseDTO() {}

    public Long getReportID() { return reportID; }
    public void setReportID(Long reportID) { this.reportID = reportID; }

    public ReportScope getScope() { return scope; }
    public void setScope(ReportScope scope) { this.scope = scope; }

    public Long getScopeRefId() { return scopeRefId; }
    public void setScopeRefId(Long scopeRefId) { this.scopeRefId = scopeRefId; }

    public Instant getGeneratedDate() { return generatedDate; }
    public void setGeneratedDate(Instant generatedDate) { this.generatedDate = generatedDate; }

    public Map<String, Double> getMetrics() { return metrics; }
    public void setMetrics(Map<String, Double> metrics) { this.metrics = metrics; }
}
