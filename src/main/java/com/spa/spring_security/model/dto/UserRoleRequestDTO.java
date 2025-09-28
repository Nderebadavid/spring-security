package com.spa.spring_security.model.dto;


import com.spa.spring_security.model.entity.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Set;

@Data
public class UserRoleRequestDTO {
    @NotNull(message = "User ID is required")
    private  Long userId;
    @NotNull(message = "At least one role ID is required")
    private Set<Role> roles;
}

