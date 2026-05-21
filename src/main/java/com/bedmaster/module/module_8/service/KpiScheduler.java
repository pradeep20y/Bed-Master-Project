package com.bedmaster.module.module_8.service;

import com.bedmaster.module.module_2.entity.Unit;
import com.bedmaster.module.module_2.repository.FacilityRepository;
import com.bedmaster.module.module_2.repository.UnitRepository;
import com.bedmaster.module.module_8.dto.KpiSnapshotDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class KpiScheduler {

    private static final Logger log = LoggerFactory.getLogger(KpiScheduler.class);

    private final KpiCalculationService kpiService;
    private final OpsReportService opsReportService;
    private final FacilityRepository facilityRepository;
    private final UnitRepository unitRepository;

    public KpiScheduler(KpiCalculationService kpiService,
                        OpsReportService opsReportService,
                        FacilityRepository facilityRepository,
                        UnitRepository unitRepository) {
        this.kpiService          = kpiService;
        this.opsReportService    = opsReportService;
        this.facilityRepository  = facilityRepository;
        this.unitRepository      = unitRepository;
    }

    // Runs every 5 minutes. Computes a facility-wide snapshot and saves it to the database.
    // The /ops/reports/latest endpoint reads this most recent row for the live dashboard.
    @Scheduled(fixedDelayString = "${kpi.facility.refresh-ms:300000}", initialDelay = 10_000)
    public void refreshFacilitySnapshot() {
        log.info("[scheduler] refreshFacilitySnapshot triggered");
        try {
            facilityRepository.findAll().forEach(facility -> {
                KpiSnapshotDTO snapshot = kpiService.computeFacilitySnapshot(
                        facility.getFacilityID().longValue());
                opsReportService.save(snapshot);
                log.debug("[scheduler] facility {} saved: occupancy={}%",
                        facility.getFacilityID(), snapshot.getOccupancyPct());
            });
        } catch (Exception ex) {
            log.error("[scheduler] refreshFacilitySnapshot failed", ex);
        }
    }

    // Runs every hour. Computes a snapshot for each unit individually and saves each one.
    // Builds up unit-level history for trend analysis.
    @Scheduled(cron = "${kpi.hourly.cron:0 0 * * * *}")
    public void persistHourlyUnitSnapshots() {
        List<Unit> units = unitRepository.findAll();
        log.info("[scheduler] persistHourlyUnitSnapshots: {} units", units.size());
        for (Unit unit : units) {
            try {
                KpiSnapshotDTO snapshot = kpiService.computeUnitSnapshot(unit.getUnitID());
                opsReportService.save(snapshot);
                log.debug("[scheduler] unit {} saved: occupancy={}%",
                        unit.getUnitID(), snapshot.getOccupancyPct());
            } catch (Exception ex) {
                log.error("[scheduler] unit {} snapshot failed", unit.getUnitID(), ex);
            }
        }
    }
}
