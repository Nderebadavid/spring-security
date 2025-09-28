package com.spa.spring_security.model.dto;


import com.spa.spring_security.model.entity.Permission;
import com.spa.spring_security.model.entity.Role;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleResponseDTO {
    private Long id;
    private String name;
    private String description;
    private Set<String> permissions;


    public static RoleResponseDTO fromRole(com.spa.spring_security.model.entity.Role role) {
        return RoleResponseDTO.builder()
                .id(role.getId())
                .name(role.getName())
                .description(role.getDescription())
                .permissions(role.getPermissions().stream()
                        .map(Permission::getName)
                        .collect(Collectors.toSet()))
                .build();
    }
}
