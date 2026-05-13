package com.bedmaster.module.module_3.Service;

import com.bedmaster.module.module_1.entity.UserRole;
import com.bedmaster.module.module_1.repository.UserRepo;
import com.bedmaster.module.module_3.Enum.Status;
import com.bedmaster.module.module_3.Repository.AdmissionRequestRepo;
import com.bedmaster.module.module_3.entity.AdmissionRequest;
import com.bedmaster.module.module_9.enums.Category;
import com.bedmaster.module.module_9.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

// Polls every 15 minutes for OPEN admission requests that have been waiting more than
// 2 hours without a bed assignment. Fires a one-time ASSIGNMENT notification to all
// Bed Managers and Admissions staff. The waitAlerted flag prevents repeat alerts.
//@Slf4j
//@Component
//@RequiredArgsConstructor
//public class AdmissionWaitScheduler {
//
//    private static final long WAIT_THRESHOLD_HOURS = 2;
//
//    private final AdmissionRequestRepo admissionRequestRepo;
//    private final NotificationService notificationService;
//    private final UserRepo userRepo;
//
//    @Scheduled(fixedDelayString = "PT15M")
//    @Transactional
//    public void alertStaleAdmissions() {
//        LocalDateTime threshold = LocalDateTime.now().minusHours(WAIT_THRESHOLD_HOURS);
//
//        List<AdmissionRequest> stale = admissionRequestRepo
//                .findStaleOpenRequests(Status.Open, threshold);
//
//        if (stale.isEmpty()) {
//            return;
//        }
//
//        log.info("AdmissionWaitScheduler: {} stale open request(s) found", stale.size());
//
//        List<Long> targetUserIds = userRepo
//                .findByRoleIn(List.of(UserRole.ROLE_BED_MANAGER, UserRole.ROLE_ADMISSIONS))
//                .stream()
//                .map(u -> u.getId())
//                .toList();
//
//        for (AdmissionRequest request : stale) {
//            String message = "Admission request #" + request.getRequestID()
//                    + " (Priority: " + request.getPriority() + ") has been waiting "
//                    + WAIT_THRESHOLD_HOURS + "+ hours without a bed assignment.";
//
//            targetUserIds.forEach(userId ->
//                    notificationService.createNotification(userId, message, Category.ASSIGNMENT));
//
//            request.setWaitAlerted(true);
//            admissionRequestRepo.save(request);
//
//            log.info("Wait alert dispatched for admission request #{}", request.getRequestID());
//        }
//    }
//}
