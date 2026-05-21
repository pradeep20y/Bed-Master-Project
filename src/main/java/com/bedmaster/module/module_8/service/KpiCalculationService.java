package com.bedmaster.module.module_8.service;

import com.bedmaster.module.module_2.entity.Bed;
import com.bedmaster.module.module_2.enums.BedStatus;
import com.bedmaster.module.module_2.repository.BedRepository;
import com.bedmaster.module.module_2.repository.RoomRepository;
import com.bedmaster.module.module_2.repository.UnitRepository;
import com.bedmaster.module.module_3.Enum.Status;
import com.bedmaster.module.module_3.Repository.AdmissionRequestRepo;
import com.bedmaster.module.module_3.entity.AdmissionRequest;
import com.bedmaster.module.module_4.entity.PatientStay;
import com.bedmaster.module.module_4.enums.StayStatus;
import com.bedmaster.module.module_4.repository.PatientStayRepository;
import com.bedmaster.module.module_6.entity.CleanRequest;
import com.bedmaster.module.module_6.enums.CleanStatus;
import com.bedmaster.module.module_6.enums.OOSStatus;
import com.bedmaster.module.module_6.repository.BedOOSRepository;
import com.bedmaster.module.module_6.repository.CleanRequestRepository;
import com.bedmaster.module.module_7.entity.BedRelease;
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
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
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
    private final AdmissionRequestRepo admissionRequestRepo;
    private final PatientStayRepository patientStayRepository;

    public KpiCalculationService(BedRepository bedRepository,
                                 RoomRepository roomRepository,
                                 UnitRepository unitRepository,
                                 CleanRequestRepository cleanRequestRepository,
                                 BedOOSRepository bedOOSRepository,
                                 DischargePlanRepository dischargePlanRepository,
                                 BedReleaseRepository bedReleaseRepository,
                                 AdmissionRequestRepo admissionRequestRepo,
                                 PatientStayRepository patientStayRepository) {
        this.bedRepository            = bedRepository;
        this.roomRepository           = roomRepository;
        this.unitRepository           = unitRepository;
        this.cleanRequestRepository   = cleanRequestRepository;
        this.bedOOSRepository         = bedOOSRepository;
        this.dischargePlanRepository  = dischargePlanRepository;
        this.bedReleaseRepository     = bedReleaseRepository;
        this.admissionRequestRepo     = admissionRequestRepo;
        this.patientStayRepository    = patientStayRepository;
    }

    // Computes facility-wide KPI snapshot. Called by the 5-minute scheduler.
    // facilityId=null means all facilities (whole hospital).
    @Transactional(readOnly = true)
    public KpiSnapshotDTO computeFacilitySnapshot(Long facilityId) {
        log.debug("Computing facility snapshot for facilityId={}", facilityId);

        List<Bed> allBeds = loadBedsForFacility(facilityId);
        Map<BedStatus, Long> counts = countByStatus(allBeds);

        long total     = allBeds.size();
        long occupied  = counts.getOrDefault(BedStatus.OCCUPIED, 0L);
        long available = counts.getOrDefault(BedStatus.AVAILABLE, 0L);
        long cleaning  = counts.getOrDefault(BedStatus.CLEANING, 0L)
                       + counts.getOrDefault(BedStatus.DIRTY, 0L);
        long oos       = bedOOSRepository.countByStatus(OOSStatus.Active);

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

        long total     = unitBeds.size();
        long occupied  = counts.getOrDefault(BedStatus.OCCUPIED, 0L);
        long available = counts.getOrDefault(BedStatus.AVAILABLE, 0L);
        long cleaning  = counts.getOrDefault(BedStatus.CLEANING, 0L)
                       + counts.getOrDefault(BedStatus.DIRTY, 0L);
        long oos       = countActiveOOSInBeds(unitBeds);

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
    // Filters at the DB layer (status + cutoff) so we don't pull all clean rows into memory.
    private Double computeAvgTurnaroundMinutes() {
        Instant cutoff = Instant.now().minus(24, ChronoUnit.HOURS);
        List<CleanRequest> recentCleans = cleanRequestRepository
                .findByStatusAndCompletedDateAfter(CleanStatus.Completed, cutoff);
        if (recentCleans.isEmpty()) return 0.0;
        double avg = recentCleans.stream()
                .mapToLong(c -> Duration.between(c.getRequestedDate(), c.getCompletedDate()).toMinutes())
                .average()
                .orElse(0.0);
        return round1(avg);
    }

    // Per-unit active OOS count, filtered at the DB layer to the unit's bed-id set.
    private Long countActiveOOSInBeds(List<Bed> beds) {
        if (beds.isEmpty()) return 0L;
        Set<Long> bedIds = beds.stream().map(Bed::getBedID).collect(Collectors.toSet());
        return bedOOSRepository.countByStatusAndBedIDIn(OOSStatus.Active, bedIds);
    }

    // Returns [readyCount, pendingCount, completedTodayCount] — counted directly in SQL.
    private long[] computeDischargeCounts() {
        long ready          = dischargePlanRepository.countByStatus(DischargeStatus.READY);
        long pending        = dischargePlanRepository.countByStatus(DischargeStatus.PLANNED);
        long completedToday = dischargePlanRepository.countByStatusAndEdd(DischargeStatus.COMPLETED, LocalDate.now());
        return new long[]{ready, pending, completedToday};
    }

    // Avg(now - CreatedDate) in minutes for admission requests still in OPEN status.
    private Double computeAvgWaitTimeMinutes() {
        List<AdmissionRequest> open = admissionRequestRepo.findByStatus(Status.Open);
        if (open.isEmpty()) return 0.0;
        LocalDateTime now = LocalDateTime.now();
        double avg = open.stream()
                .map(AdmissionRequest::getCreatedDate)
                .filter(d -> d != null)
                .mapToLong(d -> Duration.between(d, now).toMinutes())
                .average()
                .orElse(0.0);
        return round1(avg);
    }

    // Avg(BedRelease.releasedDate - PatientStay.admissionDate) in days for DISCHARGED stays
    // that have a matching BedRelease row. Stays without a release row are skipped.
    private Double computeAvgLosDays() {
        List<PatientStay> discharged = patientStayRepository.findByStatus(StayStatus.DISCHARGED);
        if (discharged.isEmpty()) return 0.0;
        double avg = discharged.stream()
                .map(this::daysFromAdmissionToRelease)
                .filter(Optional::isPresent)
                .mapToLong(Optional::get)
                .average()
                .orElse(0.0);
        return round1(avg);
    }

    private Optional<Long> daysFromAdmissionToRelease(PatientStay stay) {
        if (stay.getAdmissionDate() == null || stay.getStayID() == null) return Optional.empty();
        return bedReleaseRepository.findByStayID(stay.getStayID())
                .map(BedRelease::getReleasedDate)
                .map(rel -> ChronoUnit.DAYS.between(
                        stay.getAdmissionDate().toLocalDate(),
                        rel));
    }

    private double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
