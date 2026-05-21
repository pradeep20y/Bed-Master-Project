package com.bedmaster.module.module_7.repository;

import com.bedmaster.module.module_7.entity.DischargePlan;
import com.bedmaster.module.module_7.enums.DischargeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DischargePlanRepository extends JpaRepository<DischargePlan, Long> {
    Optional<DischargePlan> findByStayID(Long stayID);
    List<DischargePlan> findAllByStatus(DischargeStatus status);

    // Used by module_8 KPI for discharge counts on the dashboard.
    long countByStatus(DischargeStatus status);

    long countByStatusAndEdd(DischargeStatus status, LocalDate date);
}