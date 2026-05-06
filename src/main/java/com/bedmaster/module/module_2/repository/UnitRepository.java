package com.bedmaster.module.module_2.repository;

import com.bedmaster.module.module_2.entity.Unit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UnitRepository extends JpaRepository<Unit, Integer> {
    List<Unit> findByFacilityID(Integer facilityID);
}
