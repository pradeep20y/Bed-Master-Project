//package com.bedmaster.module.module_3.Service.Impl;
//
//import com.bedmaster.module.module_3.DTO.TriageDTO;
//import com.bedmaster.module.module_3.Exceptions.ResourceNotFoundException;
//import com.bedmaster.module.module_3.Exceptions.ValidationException;
//import com.bedmaster.module.module_3.Repository.AdmissionRequestRepo;
//import com.bedmaster.module.module_3.Repository.TriageRepo;
//import com.bedmaster.module.module_3.Service.TriageService;
//import com.bedmaster.module.module_3.entity.AdmissionRequest;
//import com.bedmaster.module.module_3.entity.TriageNotes;
//import jakarta.annotation.PostConstruct;
//import jakarta.transaction.Transactional;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.time.LocalDateTime;
//import java.util.List;
//
//@Service
//public class TriageServiceImpl implements TriageService {
//
//    @Autowired
//    TriageRepo triageRepo;
//    @Autowired
//    AdmissionRequestRepo admissionRequestRepo;
//
//
//    private long triageCounter;
//
//    @PostConstruct
//    private void initCounters() {
//        triageCounter = triageRepo.findMaxTriageId() + 1;
//    }
//
//    public void createTriageNotes(Long requestId, TriageNotes triageNotes) {
//        // FIX 3: Validate required fields before touching the DB
//        if (triageNotes.getNotes() == null || triageNotes.getNotes().isBlank())
//            throw new RuntimeException("Triage notes content cannot be empty");
//        if (triageNotes.getAssessedBy() == null || triageNotes.getAssessedBy().isBlank())
//            throw new RuntimeException("AssessedBy cannot be empty");
//
//        // fetch parent AdmissionRequest by ID
//        AdmissionRequest admissionRequest = admissionRequestRepo.findById(requestId)
//                .orElseThrow(() -> new ValidationException("Admission Request Not found"));
//
//        //link both entities.Hibernate will automatically insert the parent’s RequestID into the triage_notes table as a foreign key.
//        // That’s the right way to model the relationship.
//        triageNotes.setAdmissionRequest(admissionRequest);
//        String Notes = triageNotes.getNotes();
//        String assignedBy = triageNotes.getAssessedBy();
//        triageNotes.setAssessedDate(LocalDateTime.now());
//        triageNotes.setTriageID(triageCounter++);
//
//        triageRepo.save(triageNotes);
//
//    }
//
//    public List<TriageDTO> getNotes(Long requestID) {
//
//        if (!admissionRequestRepo.existsById(requestID))
//            throw new ResourceNotFoundException(
//                    "Admission Request not found for ID: " + requestID);
//
//        List<TriageNotes> notes = triageRepo.findByAdmissionRequest_RequestID(requestID);
//
//        // UPDATE: Pass vitals fields into TriageDTO constructor
//        return notes.stream()
//                .map(n -> new TriageDTO(
//                        n.getTriageID(),
//                        n.getAssessedBy(),
//                        n.getAssessedDate(),
//                        n.getNotes(),
//                        n.getAdmissionRequest().getRequestID(),
//                        // ── NEW vitals fields ──
//                        n.getTemperature(),
//                        n.getHeartRate(),
//                        n.getOxygenSaturation(),
//                        n.getBloodPressure()
//                )).toList();
//    }
//
//    @Transactional
//    public String deleteNote(Long triageID) {
//
//        // FIX 4: Throw instead of catching silently
//        if (!triageRepo.existsById(triageID))
//            throw new ResourceNotFoundException(
//                    "Triage Note not found for ID: " + triageID);
//
//        triageRepo.deleteById(triageID);
//        return "Deletion Success";
//    }
//
//
////    @Transactional
////    public String deleteNote(Long requestID) {
////        try {
////            triageRepo.deleteById(requestID);
////            return "Deletion Success";
////        } catch (Exception e) {
////            return "triage note does not exist: " + e.getMessage();
////        }
////    }
//
//}


///-------------------------------------------------------------------------


package com.bedmaster.module.module_3.Service.Impl;

import com.bedmaster.module.module_3.DTO.TriageDTO;
import com.bedmaster.module.module_3.Exceptions.ResourceNotFoundException;
import com.bedmaster.module.module_3.Exceptions.ValidationException;
import com.bedmaster.module.module_3.Repository.AdmissionRequestRepo;
import com.bedmaster.module.module_3.Repository.TriageRepo;
import com.bedmaster.module.module_3.Service.TriageService;
import com.bedmaster.module.module_3.entity.AdmissionRequest;
import com.bedmaster.module.module_3.entity.TriageNotes;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TriageServiceImpl implements TriageService {

    @Autowired
    TriageRepo triageRepo;
    @Autowired
    AdmissionRequestRepo admissionRequestRepo;

    private long triageCounter;

    @PostConstruct
    private void initCounters() {
        triageCounter = triageRepo.findMaxTriageId() + 1;
    }

    public void createTriageNotes(Long requestId, TriageNotes triageNotes) {

        // FIX 3: ValidationException for bad input — not RuntimeException
        if (triageNotes.getNotes() == null || triageNotes.getNotes().isBlank())
            throw new ValidationException("Triage notes content cannot be empty");
        if (triageNotes.getAssessedBy() == null || triageNotes.getAssessedBy().isBlank())
            throw new ValidationException("AssessedBy cannot be empty");

        // FIX 4: ResourceNotFoundException for missing record — not ValidationException
        AdmissionRequest admissionRequest = admissionRequestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Admission Request not found for ID: " + requestId));

        triageNotes.setAdmissionRequest(admissionRequest);
        // FIX 5: Removed dead variable reads (Notes, assignedBy) — validation above covers them
        triageNotes.setAssessedDate(LocalDateTime.now());
        triageNotes.setTriageID(triageCounter++);

        triageRepo.save(triageNotes);
    }

    public List<TriageDTO> getNotes(Long requestID) {

        if (!admissionRequestRepo.existsById(requestID))
            throw new ResourceNotFoundException(
                    "Admission Request not found for ID: " + requestID);

        List<TriageNotes> notes = triageRepo.findByAdmissionRequest_RequestID(requestID);

        return notes.stream()
                .map(n -> new TriageDTO(
                        n.getTriageID(),
                        n.getAssessedBy(),
                        n.getAssessedDate(),
                        n.getNotes(),
                        n.getAdmissionRequest().getRequestID(),
                        n.getTemperature(),
                        n.getHeartRate(),
                        n.getOxygenSaturation(),
                        n.getBloodPressure()
                )).toList();
    }

    @Transactional
    public String deleteNote(Long triageID) {
        if (!triageRepo.existsById(triageID))
            throw new ResourceNotFoundException(
                    "Triage Note not found for ID: " + triageID);

        triageRepo.deleteById(triageID);
        return "Deletion Success";
    }
}