
package com.bedmaster.module.module_6.repository;

import com.bedmaster.module.module_6.entity.BedOOS;
import com.bedmaster.module.module_6.enums.OOSStatus;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
@Repository
public interface BedOOSRepository extends JpaRepository<BedOOS, Long>, JpaSpecificationExecutor<BedOOS> {

    @Query("SELECT b FROM BedOOS b WHERE b.bedID = :bedID AND b.status = :status ORDER BY b.startDate DESC LIMIT 1")
    Optional<BedOOS> findLatestByStatus(Long bedID, OOSStatus status);

    // Used by module_8 KPI for facility-wide OOS counts.
    long countByStatus(OOSStatus status);

    // Used by module_8 KPI for per-unit OOS counts (filters to a bed-id subset).
    long countByStatusAndBedIDIn(OOSStatus status, Collection<Long> bedIDs);
}

