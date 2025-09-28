package com.spa.spring_security.model.dto;


import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PermissionRequestDTO {
    @NotBlank(message = "Permission name is required")
    private String name;
    private String description;
}
