package com.bedmaster.module.module_1.repository;

import com.bedmaster.module.module_1.entity.UserRole;
import com.bedmaster.module.module_1.entity.UserUnit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserUnitRepository extends JpaRepository<UserUnit, Long> {

    List<UserUnit> findByUnitIdAndUser_RoleIn(Long unitId, List<UserRole> roles);

    List<UserUnit> findByUser_Id(Long userId);

    List<UserUnit> findByUnitId(Long unitId);

    boolean existsByUser_IdAndUnitId(Long userId, Long unitId);

    void deleteByUser_IdAndUnitId(Long userId, Long unitId);
}
