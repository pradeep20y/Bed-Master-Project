package com.bedmaster.module.module_1.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bedmaster.module.module_1.entity.User;
import com.bedmaster.module.module_1.entity.UserRole;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    // Used by IsolationAlertNotificationListener to broadcast to all users of given roles
    // system-wide (no unit scope), since isolation alerts are raised before bed assignment.
    List<User> findByRoleIn(List<UserRole> roles);
}
