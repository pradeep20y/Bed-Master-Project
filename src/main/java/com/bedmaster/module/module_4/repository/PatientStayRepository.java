// Purpose: Spring Data JPA repository for PatientStay entities.
// Changed: package moved from com.bedmaster.bed_service.repository to com.bedmaster.module.module_4.repository;
//          PatientStay import updated to the module_4 namespace; derived query name kept as
//          findByCurrentBedID after PatientStay field rename to currentBedID.
package com.bedmaster.module.module_4.repository;

import com.bedmaster.module.module_4.entity.PatientStay;
import com.bedmaster.module.module_4.enums.StayStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PatientStayRepository extends JpaRepository<PatientStay, Long> {
    Optional<PatientStay> findFirstByCurrentBedIDAndStatusOrderByAdmissionDateDesc(Long bedId, StayStatus status);

    // Used by module_8 KPI to compute avg length-of-stay across completed stays.
    List<PatientStay> findByStatus(StayStatus status);
}
