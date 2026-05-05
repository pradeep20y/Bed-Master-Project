package com.bedmaster.module.module_1.repository;

import com.bedmaster.module.module_1.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditRepository extends JpaRepository<AuditLog, Long> {
    // Standard CRUD operations are inherited

}