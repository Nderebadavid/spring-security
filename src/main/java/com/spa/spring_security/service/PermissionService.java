package com.spa.spring_security.service;

import com.spa.spring_security.model.dto.PermissionRequestDTO;
import com.spa.spring_security.model.dto.PermissionResponseDTO;
import com.spa.spring_security.model.entity.Permission;

import java.util.List;

public interface PermissionService {
    PermissionResponseDTO createPermission(PermissionRequestDTO permissionRequestDTO);
    PermissionResponseDTO getPermissionById(Long id);
    PermissionResponseDTO getPermissionByName(String name);
    List<PermissionResponseDTO> getAllPermissions();
    PermissionResponseDTO updatePermission(Long id, PermissionRequestDTO permissionRequestDTO);
    void deletePermissionById(Long id);
}
