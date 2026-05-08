// Purpose: Spring Data JPA repository for TransferOrder entities.
// Changed: package moved from com.bedmaster.bed_service.repository to com.bedmaster.module.module_4.repository;
//          TransferOrder import updated to the module_4 namespace.
package com.bedmaster.module.module_4.repository;

import com.bedmaster.module.module_4.entity.TransferOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferOrderRepository extends JpaRepository<TransferOrder, Long> {
}
