
package com.bedmaster.module.module_6.repository;

import com.bedmaster.module.module_6.entity.BedOOS;
import com.bedmaster.module.module_6.enums.OOSStatus;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface BedOOSRepository extends JpaRepository<BedOOS, Long>, JpaSpecificationExecutor<BedOOS> {

    @Query("SELECT b FROM BedOOS b WHERE b.bedID = :bedID AND b.status = :status ORDER BY b.startDate DESC LIMIT 1")
    Optional<BedOOS> findLatestByStatus(Long bedID, OOSStatus status);
}

