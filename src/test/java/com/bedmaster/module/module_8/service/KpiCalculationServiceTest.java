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
import com.bedmaster.module.module_6.enums.OOSStatus;
import com.bedmaster.module.module_6.repository.BedOOSRepository;
import com.bedmaster.module.module_6.repository.CleanRequestRepository;
import com.bedmaster.module.module_7.entity.BedRelease;
import com.bedmaster.module.module_7.enums.DischargeStatus;
import com.bedmaster.module.module_7.repository.BedReleaseRepository;
import com.bedmaster.module.module_7.repository.DischargePlanRepository;
import com.bedmaster.module.module_8.dto.KpiSnapshotDTO;
import com.bedmaster.module.module_8.enums.ReportScope;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KpiCalculationServiceTest {

    @Mock private BedRepository bedRepository;
    @Mock private RoomRepository roomRepository;
    @Mock private UnitRepository unitRepository;
    @Mock private CleanRequestRepository cleanRequestRepository;
    @Mock private BedOOSRepository bedOOSRepository;
    @Mock private DischargePlanRepository dischargePlanRepository;
    @Mock private BedReleaseRepository bedReleaseRepository;
    @Mock private AdmissionRequestRepo admissionRequestRepo;
    @Mock private PatientStayRepository patientStayRepository;

    @InjectMocks
    private KpiCalculationService service;

    @Test
    void computeFacilitySnapshot_aggregatesBedCountsAndDischarges() {
        // 5 beds: 3 occupied, 1 available, 1 cleaning, 0 dirty
        when(bedRepository.findAll()).thenReturn(List.of(
                bedWithStatus(1L, BedStatus.OCCUPIED),
                bedWithStatus(2L, BedStatus.OCCUPIED),
                bedWithStatus(3L, BedStatus.OCCUPIED),
                bedWithStatus(4L, BedStatus.AVAILABLE),
                bedWithStatus(5L, BedStatus.CLEANING)
        ));
        when(bedOOSRepository.countByStatus(OOSStatus.Active)).thenReturn(2L);
        when(dischargePlanRepository.countByStatus(DischargeStatus.READY)).thenReturn(4L);
        when(dischargePlanRepository.countByStatus(DischargeStatus.PLANNED)).thenReturn(7L);
        when(dischargePlanRepository.countByStatusAndEdd(eq(DischargeStatus.COMPLETED), any(LocalDate.class)))
                .thenReturn(3L);
        when(cleanRequestRepository.findByStatusAndCompletedDateAfter(any(), any()))
                .thenReturn(Collections.emptyList());
        when(admissionRequestRepo.findByStatus(Status.Open)).thenReturn(Collections.emptyList());
        when(patientStayRepository.findByStatus(StayStatus.DISCHARGED)).thenReturn(Collections.emptyList());

        KpiSnapshotDTO snap = service.computeFacilitySnapshot(null);

        assertThat(snap.getScope()).isEqualTo(ReportScope.FACILITY);
        assertThat(snap.getTotalBeds()).isEqualTo(5L);
        assertThat(snap.getOccupiedBeds()).isEqualTo(3L);
        assertThat(snap.getAvailableBeds()).isEqualTo(1L);
        assertThat(snap.getCleaningBeds()).isEqualTo(1L);
        assertThat(snap.getOosBeds()).isEqualTo(2L);
        assertThat(snap.getOccupancyPct()).isEqualTo(60.0);
        assertThat(snap.getReadyDischarges()).isEqualTo(4L);
        assertThat(snap.getPendingDischarges()).isEqualTo(7L);
        assertThat(snap.getDischargesToday()).isEqualTo(3L);
        assertThat(snap.getAvgTurnaroundMinutes()).isEqualTo(0.0);
        assertThat(snap.getAvgLosDays()).isEqualTo(0.0);
        assertThat(snap.getAvgWaitTimeMinutes()).isEqualTo(0.0);
    }

    @Test
    void computeFacilitySnapshot_emptyHospital_doesNotDivideByZero() {
        when(bedRepository.findAll()).thenReturn(Collections.emptyList());
        when(bedOOSRepository.countByStatus(OOSStatus.Active)).thenReturn(0L);
        lenient().when(dischargePlanRepository.countByStatus(any())).thenReturn(0L);
        lenient().when(dischargePlanRepository.countByStatusAndEdd(any(), any())).thenReturn(0L);
        when(cleanRequestRepository.findByStatusAndCompletedDateAfter(any(), any()))
                .thenReturn(Collections.emptyList());
        when(admissionRequestRepo.findByStatus(Status.Open)).thenReturn(Collections.emptyList());
        when(patientStayRepository.findByStatus(StayStatus.DISCHARGED)).thenReturn(Collections.emptyList());

        KpiSnapshotDTO snap = service.computeFacilitySnapshot(null);

        assertThat(snap.getTotalBeds()).isEqualTo(0L);
        assertThat(snap.getOccupancyPct()).isEqualTo(0.0);
    }

    @Test
    void computeAvgLosDays_averagesDaysAcrossDischargedStays() {
        // Stay 101: admitted 5 days ago, released today  → 5 days
        // Stay 102: admitted 3 days ago, released today  → 3 days
        // Expected average: 4.0 days
        LocalDate today = LocalDate.now();
        PatientStay stay1 = stayWithId(101L, today.minusDays(5).atStartOfDay());
        PatientStay stay2 = stayWithId(102L, today.minusDays(3).atStartOfDay());

        when(bedRepository.findAll()).thenReturn(Collections.emptyList());
        when(bedOOSRepository.countByStatus(OOSStatus.Active)).thenReturn(0L);
        lenient().when(dischargePlanRepository.countByStatus(any())).thenReturn(0L);
        lenient().when(dischargePlanRepository.countByStatusAndEdd(any(), any())).thenReturn(0L);
        when(cleanRequestRepository.findByStatusAndCompletedDateAfter(any(), any()))
                .thenReturn(Collections.emptyList());
        when(admissionRequestRepo.findByStatus(Status.Open)).thenReturn(Collections.emptyList());
        when(patientStayRepository.findByStatus(StayStatus.DISCHARGED)).thenReturn(List.of(stay1, stay2));
        when(bedReleaseRepository.findByStayID(101L)).thenReturn(Optional.of(releaseFor(101L, today)));
        when(bedReleaseRepository.findByStayID(102L)).thenReturn(Optional.of(releaseFor(102L, today)));

        KpiSnapshotDTO snap = service.computeFacilitySnapshot(null);

        assertThat(snap.getAvgLosDays()).isEqualTo(4.0);
    }

    @Test
    void computeAvgWaitTimeMinutes_averagesAcrossOpenRequests() {
        // Two open admissions created 60 and 90 minutes ago → expected avg ≈ 75 min
        LocalDateTime now = LocalDateTime.now();
        AdmissionRequest r1 = openRequest(now.minusMinutes(60));
        AdmissionRequest r2 = openRequest(now.minusMinutes(90));

        when(bedRepository.findAll()).thenReturn(Collections.emptyList());
        when(bedOOSRepository.countByStatus(OOSStatus.Active)).thenReturn(0L);
        lenient().when(dischargePlanRepository.countByStatus(any())).thenReturn(0L);
        lenient().when(dischargePlanRepository.countByStatusAndEdd(any(), any())).thenReturn(0L);
        when(cleanRequestRepository.findByStatusAndCompletedDateAfter(any(), any()))
                .thenReturn(Collections.emptyList());
        when(admissionRequestRepo.findByStatus(Status.Open)).thenReturn(List.of(r1, r2));
        when(patientStayRepository.findByStatus(StayStatus.DISCHARGED)).thenReturn(Collections.emptyList());

        KpiSnapshotDTO snap = service.computeFacilitySnapshot(null);

        // Tolerate ~1 minute of clock drift between test setup and service call.
        assertThat(snap.getAvgWaitTimeMinutes()).isCloseTo(75.0, within(1.0));
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private static Bed bedWithStatus(Long id, BedStatus status) {
        Bed b = new Bed();
        b.setBedID(id);
        b.setStatus(status);
        return b;
    }

    private static PatientStay stayWithId(Long stayId, LocalDateTime admitted) {
        PatientStay s = new PatientStay();
        s.setStayID(stayId);
        s.setAdmissionDate(admitted);
        s.setStatus(StayStatus.DISCHARGED);
        return s;
    }

    private static BedRelease releaseFor(Long stayId, LocalDate releasedDate) {
        BedRelease r = new BedRelease();
        r.setStayID(stayId);
        r.setReleasedDate(releasedDate);
        return r;
    }

    private static AdmissionRequest openRequest(LocalDateTime created) {
        AdmissionRequest a = new AdmissionRequest();
        a.setStatus(Status.Open);
        a.setCreatedDate(created);
        return a;
    }
}
