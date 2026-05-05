package com.bedmaster.module.module_2.inventory.repository;

import com.bedmaster.module.module_2.inventory.entity.Facility;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FacilityRepository extends JpaRepository<Facility, Integer> {}