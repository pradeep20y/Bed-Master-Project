package com.bedmaster.module.module_1.dto;


import com.bedmaster.module.module_1.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String name;
    private UserRole role;
    private String phone;
    private String email;

}
