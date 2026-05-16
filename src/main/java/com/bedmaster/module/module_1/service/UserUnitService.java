package com.bedmaster.module.module_1.service;

import com.bedmaster.module.module_1.annotation.AuditLog;
import com.bedmaster.module.module_1.dto.UserUnitRequest;
import com.bedmaster.module.module_1.dto.UserUnitResponse;
import com.bedmaster.module.module_1.entity.User;
import com.bedmaster.module.module_1.entity.UserUnit;
import com.bedmaster.module.module_1.repository.UserRepo;
import com.bedmaster.module.module_1.repository.UserUnitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserUnitService {

    private final UserUnitRepository userUnitRepository;
    private final UserRepo userRepo;

    public UserUnitService(UserUnitRepository userUnitRepository, UserRepo userRepo) {
        this.userUnitRepository = userUnitRepository;
        this.userRepo = userRepo;
    }

    @AuditLog(action = "ASSIGN_USER_TO_UNIT")
    @Transactional
    public UserUnitResponse assignUserToUnit(Long userId, UserUnitRequest request) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        if (userUnitRepository.existsByUser_IdAndUnitId(userId, request.getUnitId())) {
            throw new RuntimeException("User " + userId + " is already assigned to unit " + request.getUnitId());
        }

        UserUnit userUnit = new UserUnit();
        userUnit.setUser(user);
        userUnit.setUnitId(request.getUnitId());
        userUnit.setPrimary(request.isPrimary());

        return toResponse(userUnitRepository.save(userUnit));
    }

    @AuditLog(action = "REMOVE_USER_FROM_UNIT")
    @Transactional
    public void removeUserFromUnit(Long userId, Long unitId) {
        if (!userUnitRepository.existsByUser_IdAndUnitId(userId, unitId)) {
            throw new RuntimeException("No assignment found for user " + userId + " in unit " + unitId);
        }
        userUnitRepository.deleteByUser_IdAndUnitId(userId, unitId);
    }

    @Transactional(readOnly = true)
    public List<UserUnitResponse> getUnitsForUser(Long userId) {
        return userUnitRepository.findByUser_Id(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserUnitResponse> getUsersInUnit(Long unitId) {
        return userUnitRepository.findByUnitId(unitId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private UserUnitResponse toResponse(UserUnit u) {
        return new UserUnitResponse(
                u.getId(),
                u.getUser().getId(),
                u.getUser().getName(),
                u.getUnitId(),
                u.isPrimary(),
                u.getAssignedDate()
        );
    }
}
