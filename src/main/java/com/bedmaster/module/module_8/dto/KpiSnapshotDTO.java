package com.bedmaster.module.module_8.dto;

import com.bedmaster.module.module_8.enums.ReportScope;

import java.time.Instant;

public class KpiSnapshotDTO {

    private ReportScope scope;
    private Long scopeRefId;
    private Instant generatedDate;

    // Census
    private Long totalBeds;
    private Long occupiedBeds;
    private Long availableBeds;
    private Long cleaningBeds;
    private Long oosBeds;

    // Occupancy
    private Double occupancyPct;

    // WaitTime — avg minutes an OPEN admission request has been waiting
    private Double avgWaitTimeMinutes;

    // TurnaroundTAT — avg minutes from bed release to clean complete (last 24h)
    private Double avgTurnaroundMinutes;

    // LOS — avg days from admission to bed release
    private Double avgLosDays;

    // Discharge counts
    private Long dischargesToday;
    private Long pendingDischarges;
    private Long readyDischarges;

    public KpiSnapshotDTO() {}

    public ReportScope getScope() { return scope; }
    public void setScope(ReportScope scope) { this.scope = scope; }

    public Long getScopeRefId() { return scopeRefId; }
    public void setScopeRefId(Long scopeRefId) { this.scopeRefId = scopeRefId; }

    public Instant getGeneratedDate() { return generatedDate; }
    public void setGeneratedDate(Instant generatedDate) { this.generatedDate = generatedDate; }

    public Long getTotalBeds() { return totalBeds; }
    public void setTotalBeds(Long totalBeds) { this.totalBeds = totalBeds; }

    public Long getOccupiedBeds() { return occupiedBeds; }
    public void setOccupiedBeds(Long occupiedBeds) { this.occupiedBeds = occupiedBeds; }

    public Long getAvailableBeds() { return availableBeds; }
    public void setAvailableBeds(Long availableBeds) { this.availableBeds = availableBeds; }

    public Long getCleaningBeds() { return cleaningBeds; }
    public void setCleaningBeds(Long cleaningBeds) { this.cleaningBeds = cleaningBeds; }

    public Long getOosBeds() { return oosBeds; }
    public void setOosBeds(Long oosBeds) { this.oosBeds = oosBeds; }

    public Double getOccupancyPct() { return occupancyPct; }
    public void setOccupancyPct(Double occupancyPct) { this.occupancyPct = occupancyPct; }

    public Double getAvgWaitTimeMinutes() { return avgWaitTimeMinutes; }
    public void setAvgWaitTimeMinutes(Double avgWaitTimeMinutes) { this.avgWaitTimeMinutes = avgWaitTimeMinutes; }

    public Double getAvgTurnaroundMinutes() { return avgTurnaroundMinutes; }
    public void setAvgTurnaroundMinutes(Double avgTurnaroundMinutes) { this.avgTurnaroundMinutes = avgTurnaroundMinutes; }

    public Double getAvgLosDays() { return avgLosDays; }
    public void setAvgLosDays(Double avgLosDays) { this.avgLosDays = avgLosDays; }

    public Long getDischargesToday() { return dischargesToday; }
    public void setDischargesToday(Long dischargesToday) { this.dischargesToday = dischargesToday; }

    public Long getPendingDischarges() { return pendingDischarges; }
    public void setPendingDischarges(Long pendingDischarges) { this.pendingDischarges = pendingDischarges; }

    public Long getReadyDischarges() { return readyDischarges; }
    public void setReadyDischarges(Long readyDischarges) { this.readyDischarges = readyDischarges; }
}
