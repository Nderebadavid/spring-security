package com.spa.spring_security.service;


import com.spa.spring_security.model.dto.RoleRequestDTO;
import com.spa.spring_security.model.dto.RoleResponseDTO;
import com.spa.spring_security.model.entity.Permission;
import com.spa.spring_security.model.entity.Role;

import java.util.List;
import java.util.Set;

// Service layer for Role And Permission management
public interface RoleService {
    RoleResponseDTO createRole(RoleRequestDTO role);
    RoleResponseDTO getRoleById(Long id);
    RoleResponseDTO getRoleByName(String name);
    RoleResponseDTO updateRole(Long id, RoleRequestDTO role);
    List<RoleResponseDTO> getRoles();
    void deleteRoleById(Long id);
    RoleResponseDTO assignPermissionsToRole(Long roleId, Set<Long> permissionIds);
    RoleResponseDTO deletePermissionsFromRole(Long roleId, Set<Long> permissionIds);
}
