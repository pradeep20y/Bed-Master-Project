package com.bedmaster.module.module_3.Repository;


import com.bedmaster.module.module_3.entity.AdmissionRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface AdmissionRequestRepo extends JpaRepository<AdmissionRequest,Long> {

    @Query(value = "SELECT COALESCE(max(RequestId),9999) from admission_request " , nativeQuery=true)
    Long findMaxRequestId();

    @Query(value = "SELECT COALESCE(max(PatientId),69999) from admission_request" , nativeQuery = true)
    Long findMaxPatientId();
}