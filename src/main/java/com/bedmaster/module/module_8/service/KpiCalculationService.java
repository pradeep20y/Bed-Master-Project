package com.bedmaster.module.module_8.service;

import com.bedmaster.module.module_2.entity.Bed;
import com.bedmaster.module.module_2.entity.Unit;
import com.bedmaster.module.module_2.enums.BedStatus;
import com.bedmaster.module.module_2.repository.BedRepository;
import com.bedmaster.module.module_2.repository.RoomRepository;
import com.bedmaster.module.module_2.repository.UnitRepository;
import com.bedmaster.module.module_6.entity.CleanRequest;
import com.bedmaster.module.module_6.enums.CleanStatus;
import com.bedmaster.module.module_6.enums.OOSStatus;
import com.bedmaster.module.module_6.repository.BedOOSRepository;
import com.bedmaster.module.module_6.repository.CleanRequestRepository;
import com.bedmaster.module.module_7.entity.DischargePlan;
import com.bedmaster.module.module_7.enums.DischargeStatus;
import com.bedmaster.module.module_7.repository.BedReleaseRepository;
import com.bedmaster.module.module_7.repository.DischargePlanRepository;
import com.bedmaster.module.module_8.dto.KpiSnapshotDTO;
import com.bedmaster.module.module_8.enums.ReportScope;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class KpiCalculationService {

    private static final Logger log = LoggerFactory.getLogger(KpiCalculationService.class);

    private final BedRepository bedRepository;
    private final RoomRepository roomRepository;
    private final UnitRepository unitRepository;
    private final CleanRequestRepository cleanRequestRepository;
    private final BedOOSRepository bedOOSRepository;
    private final DischargePlanRepository dischargePlanRepository;
    private final BedReleaseRepository bedReleaseRepository;

    public KpiCalculationService(BedRepository bedRepository,
                                 RoomRepository roomRepository,
                                 UnitRepository unitRepository,
                                 CleanRequestRepository cleanRequestRepository,
                                 BedOOSRepository bedOOSRepository,
                                 DischargePlanRepository dischargePlanRepository,
                                 BedReleaseRepository bedReleaseRepository) {
        this.bedRepository            = bedRepository;
        this.roomRepository           = roomRepository;
        this.unitRepository           = unitRepository;
        this.cleanRequestRepository   = cleanRequestRepository;
        this.bedOOSRepository         = bedOOSRepository;
        this.dischargePlanRepository  = dischargePlanRepository;
        this.bedReleaseRepository     = bedReleaseRepository;
    }

    // Computes facility-wide KPI snapshot. Called by the 5-minute scheduler.
    // facilityId=null means all facilities (whole hospital).
    @Transactional(readOnly = true)
    public KpiSnapshotDTO computeFacilitySnapshot(Long facilityId) {
        log.debug("Computing facility snapshot for facilityId={}", facilityId);

        List<Bed> allBeds = loadBedsForFacility(facilityId);
        Map<BedStatus, Long> counts = countByStatus(allBeds);

        long total    = allBeds.size();
        long occupied = counts.getOrDefault(BedStatus.OCCUPIED, 0L);
        long available = counts.getOrDefault(BedStatus.AVAILABLE, 0L);
        long cleaning = counts.getOrDefault(BedStatus.CLEANING, 0L)
                      + counts.getOrDefault(BedStatus.DIRTY, 0L);
        long oos      = countActiveOOS();

        long[] discharges = computeDischargeCounts();

        KpiSnapshotDTO dto = new KpiSnapshotDTO();
        dto.setScope(ReportScope.FACILITY);
        dto.setScopeRefId(facilityId);
        dto.setGeneratedDate(Instant.now());
        dto.setTotalBeds(total);
        dto.setOccupiedBeds(occupied);
        dto.setAvailableBeds(available);
        dto.setCleaningBeds(cleaning);
        dto.setOosBeds(oos);
        dto.setOccupancyPct(total == 0 ? 0.0 : round1(occupied * 100.0 / total));
        dto.setAvgTurnaroundMinutes(computeAvgTurnaroundMinutes());
        dto.setAvgLosDays(computeAvgLosDays());
        dto.setAvgWaitTimeMinutes(computeAvgWaitTimeMinutes());
        dto.setReadyDischarges(discharges[0]);
        dto.setPendingDischarges(discharges[1]);
        dto.setDischargesToday(discharges[2]);
        return dto;
    }

    // Computes unit-level KPI snapshot. Called by the hourly scheduler for each unit.
    @Transactional(readOnly = true)
    public KpiSnapshotDTO computeUnitSnapshot(Integer unitId) {
        log.debug("Computing unit snapshot for unitId={}", unitId);

        List<Bed> unitBeds = loadBedsForUnit(unitId);
        Map<BedStatus, Long> counts = countByStatus(unitBeds);

        long total    = unitBeds.size();
        long occupied = counts.getOrDefault(BedStatus.OCCUPIED, 0L);
        long available = counts.getOrDefault(BedStatus.AVAILABLE, 0L);
        long cleaning = counts.getOrDefault(BedStatus.CLEANING, 0L)
                      + counts.getOrDefault(BedStatus.DIRTY, 0L);
        long oos = countActiveOOSInBeds(unitBeds);

        KpiSnapshotDTO dto = new KpiSnapshotDTO();
        dto.setScope(ReportScope.UNIT);
        dto.setScopeRefId(unitId.longValue());
        dto.setGeneratedDate(Instant.now());
        dto.setTotalBeds(total);
        dto.setOccupiedBeds(occupied);
        dto.setAvailableBeds(available);
        dto.setCleaningBeds(cleaning);
        dto.setOosBeds(oos);
        dto.setOccupancyPct(total == 0 ? 0.0 : round1(occupied * 100.0 / total));
        return dto;
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private List<Bed> loadBedsForFacility(Long facilityId) {
        if (facilityId == null) {
            return bedRepository.findAll();
        }
        return unitRepository.findByFacilityID(facilityId.intValue()).stream()
                .flatMap(u -> roomRepository.findByUnitID(u.getUnitID()).stream())
                .flatMap(r -> bedRepository.findByRoomID(r.getRoomID()).stream())
                .collect(Collectors.toList());
    }

    private List<Bed> loadBedsForUnit(Integer unitId) {
        return roomRepository.findByUnitID(unitId).stream()
                .flatMap(r -> bedRepository.findByRoomID(r.getRoomID()).stream())
                .collect(Collectors.toList());
    }

    private Map<BedStatus, Long> countByStatus(List<Bed> beds) {
        return beds.stream()
                .collect(Collectors.groupingBy(Bed::getStatus, Collectors.counting()));
    }

    // Avg minutes between requestedDate and completedDate for cleans completed in the last 24h.
    private Double computeAvgTurnaroundMinutes() {
        Instant cutoff = Instant.now().minus(24, ChronoUnit.HOURS);
        List<CleanRequest> recentCleans = cleanRequestRepository.findAll().stream()
                .filter(c -> c.getStatus() == CleanStatus.Completed)
                .filter(c -> c.getCompletedDate() != null && c.getCompletedDate().isAfter(cutoff))
                .toList();
        if (recentCleans.isEmpty()) return 0.0;
        double avg = recentCleans.stream()
                .mapToLong(c -> Duration.between(c.getRequestedDate(), c.getCompletedDate()).toMinutes())
                .average()
                .orElse(0.0);
        return round1(avg);
    }

    private Long countActiveOOS() {
        return bedOOSRepository.findAll().stream()
                .filter(b -> b.getStatus() == OOSStatus.Active)
                .count();
    }

    private Long countActiveOOSInBeds(List<Bed> beds) {
        if (beds.isEmpty()) return 0L;
        java.util.Set<Long> bedIds = beds.stream()
                .map(Bed::getBedID)
                .collect(Collectors.toSet());
        return bedOOSRepository.findAll().stream()
                .filter(b -> b.getStatus() == OOSStatus.Active)
                .filter(b -> bedIds.contains(b.getBedID()))
                .count();
    }

    // Returns [readyCount, pendingCount, completedTodayCount].
    private long[] computeDischargeCounts() {
        List<DischargePlan> plans = dischargePlanRepository.findAll();
        LocalDate today = LocalDate.now();
        long ready   = plans.stream().filter(p -> p.getStatus() == DischargeStatus.READY).count();
        long pending = plans.stream().filter(p -> p.getStatus() == DischargeStatus.PLANNED).count();
        long completedToday = plans.stream()
                .filter(p -> p.getStatus() == DischargeStatus.COMPLETED)
                .filter(p -> p.getEdd() != null && p.getEdd().equals(today))
                .count();
        return new long[]{ready, pending, completedToday};
    }

    // TODO: wire AdmissionRequestRepo (module_3) when merged into main project.
    // Should compute avg(now - createdDate) in minutes for all OPEN admission requests.
    private Double computeAvgWaitTimeMinutes() {
        return 0.0;
    }

    // TODO: wire PatientStayRepository (module_4) when merged into main project.
    // Should compute avg(releasedDate - admissionDate) in days across all completed stays.
    private Double computeAvgLosDays() {
        return 0.0;
    }

    private double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
