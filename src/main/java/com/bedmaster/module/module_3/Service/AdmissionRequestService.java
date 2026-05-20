package com.bedmaster.module.module_3.Service;

import com.bedmaster.module.module_3.DTO.AdmissionRequest;
import com.bedmaster.module.module_3.DTO.AdmissionResponse;

import java.util.List;

public interface AdmissionRequestService {

    AdmissionResponse createAdmissionRequest(AdmissionRequest dto);

    List<AdmissionResponse> getAllAdmissions();

    List<AdmissionResponse> getAdmissionData(Long requestID);

    String deleteAdmission(Long requestID);

    String updateLamaFlag(Long requestID, String lamaFlag);

    AdmissionResponse updateStatus(Long requestID, String status);
}
