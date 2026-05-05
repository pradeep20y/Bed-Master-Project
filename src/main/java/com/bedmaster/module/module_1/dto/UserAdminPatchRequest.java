package com.bedmaster.module.module_1.dto;

import lombok.Data;

@Data
public class UserAdminPatchRequest {
    private String name;
    private String phone;
    private String role;
    private Boolean enabled;

    // Getters and Setters
}