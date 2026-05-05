package com.bedmaster.module.module_1.controller;

import java.util.List;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.bedmaster.module.module_1.dto.UserAdminPatchRequest;
import com.bedmaster.module.module_1.dto.UserUnitRequest;
import com.bedmaster.module.module_1.dto.UserUnitResponse;
import com.bedmaster.module.common.exceptions.UserNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.bedmaster.module.module_1.dto.UserRequest;
import com.bedmaster.module.module_1.dto.UserResponse;
import com.bedmaster.module.module_1.service.UserService;
import com.bedmaster.module.module_1.service.UserUnitService;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final UserUnitService userUnitService;

    public AdminController(UserService userService, UserUnitService userUnitService) {
        this.userService = userService;
        this.userUnitService = userUnitService;
    }

    @GetMapping("/getUsers")
    public List<UserResponse> getUsers() {
        return userService.getUser();
    }

    @GetMapping("/getUsers/{id}")
    public UserResponse getUsers(@PathVariable Long id) throws UserNotFoundException {
        return userService.getUser(id);
    }

    @PatchMapping("/updateUserRole/{email}")
    public ResponseEntity<?> patchUserByAdmin(
            @PathVariable String email,
            @RequestBody UserAdminPatchRequest patchRequest) throws JsonMappingException {
        System.out.println("admin update patch");
        UserResponse updated = userService.applyAdminPatch(email, patchRequest);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/createUsers")
    public UserResponse createUsers(@RequestBody UserRequest request) {
        return userService.signup(request);
    }

    @PutMapping("/updateUsers/{id}")
    public UserResponse updateUsers(@PathVariable Long id, @RequestBody UserRequest request) {
        return userService.updateUsers(id, request);
    }

    @DeleteMapping("/deleteUsers/{id}")
    public String deleteUsers(@PathVariable Long id) {
        return userService.deleteUsers(id);
    }

    // ── User-Unit assignment endpoints ────────────────────────────────────────

    @PostMapping("/users/{userId}/units")
    public ResponseEntity<UserUnitResponse> assignUserToUnit(
            @PathVariable Long userId,
            @RequestBody UserUnitRequest request) {
        return ResponseEntity.ok(userUnitService.assignUserToUnit(userId, request));
    }

    @DeleteMapping("/users/{userId}/units/{unitId}")
    public ResponseEntity<Void> removeUserFromUnit(
            @PathVariable Long userId,
            @PathVariable Long unitId) {
        userUnitService.removeUserFromUnit(userId, unitId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/units/{unitId}/users")
    public ResponseEntity<List<UserUnitResponse>> getUsersInUnit(@PathVariable Long unitId) {
        return ResponseEntity.ok(userUnitService.getUsersInUnit(unitId));
    }

    @GetMapping("/users/{userId}/units")
    public ResponseEntity<List<UserUnitResponse>> getUnitsForUser(@PathVariable Long userId) {
        return ResponseEntity.ok(userUnitService.getUnitsForUser(userId));
    }
}
