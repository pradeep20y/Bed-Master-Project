package com.bedmaster.module.module_2.repository;

import com.bedmaster.module.module_2.entity.Bed;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BedRepository extends JpaRepository<Bed, Long> {
    List<Bed> findByRoomID(Integer roomID);
}