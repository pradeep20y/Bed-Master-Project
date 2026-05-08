// Purpose: Spring Data JPA repository for BedAssignment entities.
// Changed: package moved from com.bedmaster.bed_service.repository to com.bedmaster.module.module_4.repository;
//          BedAssignment import updated to the module_4 namespace.
package com.bedmaster.module.module_4.repository;

import com.bedmaster.module.module_4.entity.BedAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BedAssignmentRepository extends JpaRepository<BedAssignment, Long> {
}
