package com.bedmaster.module.module_8.repository;

import com.bedmaster.module.module_8.entity.OpsReport;
import com.bedmaster.module.module_8.enums.ReportScope;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OpsReportRepository extends JpaRepository<OpsReport, Long> {

    Optional<OpsReport> findFirstByOrderByGeneratedDateDesc();

    List<OpsReport> findByScopeOrderByGeneratedDateDesc(ReportScope scope);
}
