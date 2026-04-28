package com.bedmaster.module.module_3.Repository;

import com.bedmaster.module.module_3.entity.TriageNotes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TriageRepo extends JpaRepository<TriageNotes,Long> {
    @Query(value = "SELECT COALESCE(max(TriageId),89999) from triage_notes " , nativeQuery=true)
    Long findMaxTriageId();

    List<TriageNotes> findByAdmissionRequest_RequestID(Long requestID);

    void deleteByAdmissionRequest_RequestID(Long RequestID);
}
