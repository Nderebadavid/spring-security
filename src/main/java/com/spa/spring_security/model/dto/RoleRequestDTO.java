package com.spa.spring_security.model.dto;


import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Set;

@Data
public class RoleRequestDTO {
    @NotBlank(message = "Role name is required")
    private String name;

    private String description;
    private Set<Long> permissionIds; // IDs of permissions to assign to this role

}
