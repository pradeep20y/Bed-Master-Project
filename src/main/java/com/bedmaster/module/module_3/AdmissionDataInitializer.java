package com.bedmaster.module.module_3;

import com.bedmaster.module.module_3.DTO.AdmissionRequest;
import com.bedmaster.module.module_3.Repository.AdmissionRequestRepo;
import com.bedmaster.module.module_3.Service.AdmissionRequestService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds the admission_request table on first startup when it is empty.
 * Uses AdmissionRequestService.createAdmissionRequest() so the same
 * ID-counter logic, enum validation, and audit logging apply as for a
 * real POST /admission/request call.
 */
@Component
public class AdmissionDataInitializer implements ApplicationRunner {

    private final AdmissionRequestRepo repo;
    private final AdmissionRequestService service;

    public AdmissionDataInitializer(AdmissionRequestRepo repo,
                                    AdmissionRequestService service) {
        this.repo    = repo;
        this.service = service;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repo.count() > 0) return; // already seeded — skip

        Object[][] seeds = {
            // gender, patientAge, requestSpeciality, source,       priority,   isolationFlag
            { "Male",   65, "ICU",       "ED",          "Emergent", "None"    },
            { "Female", 42, "MedSurg",   "Clinic",      "Urgent",   "Contact" },
            { "Male",   8,  "Peds",      "OR",          "Routine",  "None"    },
            { "Female", 30, "OB",        "TransferIn",  "Urgent",   "None"    },
            { "Male",   78, "StepDown",  "ED",          "Emergent", "Droplet" },
            { "Female", 55, "ICU",       "Clinic",      "Urgent",   "AirBorne"},
            { "Male",   34, "MedSurg",   "TransferIn",  "Routine",  "None"    },
            { "Female", 6,  "Peds",      "ED",          "Emergent", "None"    },
            { "Male",   50, "StepDown",  "OR",          "Routine",  "None"    },
            { "Female", 47, "MedSurg",   "Clinic",      "Urgent",   "Contact" },
        };

        for (Object[] row : seeds) {
            AdmissionRequest dto = new AdmissionRequest();
            dto.setGender((String)  row[0]);
            dto.setPatientAge((Integer) row[1]);
            dto.setRequestSpeciality((String) row[2]);
            dto.setSource((String)   row[3]);
            dto.setPriority((String) row[4]);
            dto.setIsolationFlag((String) row[5]);
            service.createAdmissionRequest(dto);
        }
    }
}
