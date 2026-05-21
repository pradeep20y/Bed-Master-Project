package com.bedmaster.module.module_6.repository;

import com.bedmaster.module.module_6.entity.CleanRequest;
import com.bedmaster.module.module_6.enums.CleanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

@Repository
public interface CleanRequestRepository extends JpaRepository<CleanRequest, Long>, JpaSpecificationExecutor<CleanRequest> {


    List<CleanRequest> findByBedIDAndStatusIn(Long bedID, Collection<CleanStatus> statuses);

    @Query("SELECT cr FROM CleanRequest cr WHERE cr.status = com.bedmaster.module.module_6.enums.CleanStatus.Queued AND cr.requestedDate < :threshold")
    List<CleanRequest> findOverdueQueued(@Param("threshold") Instant threshold);

    // Used by module_8 KPI to compute avg turnaround time over a rolling window.
    List<CleanRequest> findByStatusAndCompletedDateAfter(CleanStatus status, Instant cutoff);
}
