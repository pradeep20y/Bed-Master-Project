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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@Tag(name = "Admin - Users", description = "Administrative endpoints for managing users, roles, and user-to-unit assignments.")
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final UserUnitService userUnitService;

    public AdminController(UserService userService, UserUnitService userUnitService) {
        this.userService = userService;
        this.userUnitService = userUnitService;
    }

    @Operation(summary = "List all users", description = "Returns every user in the system. Restricted to administrators.")
    @GetMapping("/getUsers")
    public List<UserResponse> getUsers() {
        return userService.getUser();
    }

    @Operation(summary = "Get user by ID", description = "Fetches a single user by their numeric ID. Throws UserNotFoundException if no user with the given ID exists.")
    @GetMapping("/getUsers/{id}")
    public UserResponse getUsers(@PathVariable Long id) throws UserNotFoundException {
        return userService.getUser(id);
    }

    @Operation(summary = "Patch user role by email", description = "Applies an admin-level partial update (such as role changes) to the user identified by the given email address.")
    @PatchMapping("/updateUserRole/{email}")
    public ResponseEntity<?> patchUserByAdmin(
            @PathVariable String email,
            @RequestBody UserAdminPatchRequest patchRequest) throws JsonMappingException {
        System.out.println("admin update patch");
        UserResponse updated = userService.applyAdminPatch(email, patchRequest);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Create user (admin)", description = "Admin-only endpoint to create a new user account from the supplied UserRequest payload.")
    @PostMapping("/createUsers")
    public UserResponse createUsers(@RequestBody UserRequest request) {
        return userService.signup(request);
    }

    @Operation(summary = "Update user by ID", description = "Replaces the user identified by the given ID with the values supplied in the UserRequest payload.")
    @PutMapping("/updateUsers/{id}")
    public UserResponse updateUsers(@PathVariable Long id, @RequestBody UserRequest request) {
        return userService.updateUsers(id, request);
    }

    @Operation(summary = "Delete user by ID", description = "Removes the user identified by the given ID and returns a status message.")
    @DeleteMapping("/deleteUsers/{id}")
    public String deleteUsers(@PathVariable Long id) {
        return userService.deleteUsers(id);
    }

    // ── User-Unit assignment endpoints ────────────────────────────────────────

    @Operation(summary = "Assign user to unit", description = "Links a user (by userId) to the unit specified in the UserUnitRequest body, creating a user-unit assignment.")
    @PostMapping("/users/{userId}/units")
    public ResponseEntity<UserUnitResponse> assignUserToUnit(
            @PathVariable Long userId,
            @RequestBody UserUnitRequest request) {
        return ResponseEntity.ok(userUnitService.assignUserToUnit(userId, request));
    }

    @Operation(summary = "Remove user from unit", description = "Removes the assignment between the given user and unit, returning HTTP 204 on success.")
    @DeleteMapping("/users/{userId}/units/{unitId}")
    public ResponseEntity<Void> removeUserFromUnit(
            @PathVariable Long userId,
            @PathVariable Long unitId) {
        userUnitService.removeUserFromUnit(userId, unitId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List users in a unit", description = "Returns all users currently assigned to the unit identified by the given unitId.")
    @GetMapping("/units/{unitId}/users")
    public ResponseEntity<List<UserUnitResponse>> getUsersInUnit(@PathVariable Long unitId) {
        return ResponseEntity.ok(userUnitService.getUsersInUnit(unitId));
    }

    @Operation(summary = "List units for a user", description = "Returns all units the specified user is currently assigned to.")
    @GetMapping("/users/{userId}/units")
    public ResponseEntity<List<UserUnitResponse>> getUnitsForUser(@PathVariable Long userId) {
        return ResponseEntity.ok(userUnitService.getUnitsForUser(userId));
    }
}
