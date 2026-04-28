
package com.bedmaster.evs.repository;

import com.bedmaster.evs.entity.BedOOS;
import com.bedmaster.evs.enums.OOSStatus;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface BedOOSRepository extends JpaRepository<BedOOS, Long>, JpaSpecificationExecutor<BedOOS> {
    Optional<BedOOS> findFirstByBedIDAndStatusOrderByStartDateDesc(Long bedID, OOSStatus status);
}
