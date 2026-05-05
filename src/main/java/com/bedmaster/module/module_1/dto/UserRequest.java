package com.bedmaster.module.module_1.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.bedmaster.module.module_1.entity.UserRole;
import lombok.Data;

@Data
public class UserRequest {
    private String name;

    private String email;

    private String phone;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private UserRole role;
}
