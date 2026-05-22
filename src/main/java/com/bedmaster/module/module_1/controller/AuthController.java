package com.bedmaster.module.module_1.controller;

import org.springframework.web.bind.annotation.RestController;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.bedmaster.module.module_1.dto.LoginResponse;
import com.bedmaster.module.module_1.dto.UserRequest;
import com.bedmaster.module.module_1.dto.UserResponse;
import com.bedmaster.module.module_1.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;

@RestController
@Tag(name = "Authentication", description = "Endpoints for user signup, sign-in, and service health checks.")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Health check ping", description = "Simple liveness endpoint that returns 'pong' to verify the service is reachable.")
    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }

    @Operation(summary = "Register a new user", description = "Creates a new user account from the provided UserRequest payload and returns the persisted user details.")
    @SecurityRequirements({})
    @PostMapping("/signup")
    public UserResponse signup(@RequestBody UserRequest userRequest) {
        return userService.signup(userRequest);
    }

    @Operation(summary = "Sign in user", description = "Authenticates the supplied credentials and returns a LoginResponse containing the access token and user info.")
    @SecurityRequirements({})
    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@RequestBody UserRequest loginRequest) {
        LoginResponse response = userService.authenticate(loginRequest);
        return ResponseEntity.ok(response);
    }

}