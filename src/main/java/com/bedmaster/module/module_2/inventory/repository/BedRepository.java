package com.bedmaster.module.module_2.inventory.repository;

import com.bedmaster.module.module_2.inventory.entity.Bed;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BedRepository extends JpaRepository<Bed, Integer> {
    List<Bed> findByRoomID(Integer roomID);
}