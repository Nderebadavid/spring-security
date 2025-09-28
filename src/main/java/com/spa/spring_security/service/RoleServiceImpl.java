package com.spa.spring_security.service;


import com.spa.spring_security.model.dto.RoleRequestDTO;
import com.spa.spring_security.model.dto.RoleResponseDTO;
import com.spa.spring_security.model.entity.Permission;
import com.spa.spring_security.model.entity.Role;
import com.spa.spring_security.repository.PermissionRepository;
import com.spa.spring_security.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class RoleServiceImpl implements RoleService {

    private  final RoleRepository roleRepository;
    private  final PermissionRepository permissionRepository;


    @Autowired
    public RoleServiceImpl(RoleRepository roleRepository, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    @Override
    public RoleResponseDTO createRole(RoleRequestDTO request) {
        if(roleRepository.existsByName(request.getName())) throw new RuntimeException("Role already exists" + request.getName());

        var role  = Role.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();

        // Assign permissions if provided
        if(request.getPermissionIds() != null && !request.getPermissionIds().isEmpty()){
            Set<Permission> permissions = new HashSet<>(permissionRepository.findAllById(request.getPermissionIds()));
            role.setPermissions(permissions);
        }

        var savedRole = roleRepository.save(role);
        return RoleResponseDTO.fromRole(savedRole);
    }

    @Override
    public RoleResponseDTO getRoleById(Long id) {
        return null;
    }

    @Override
    public RoleResponseDTO getRoleByName(String name) {
        var role = roleRepository.findByNameWithPermissions(name)
                .orElseThrow(() -> new RuntimeException("Role not found" + name));
        return RoleResponseDTO.fromRole(role);
    }

    @Override
    public RoleResponseDTO updateRole(Long id, RoleRequestDTO request) {
        var role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found with id: " + id));

        if (request.getName() != null && !request.getName().equals(role.getName())) {
            if (roleRepository.existsByName(request.getName())) {
                throw new RuntimeException("Role already exists" + request.getName());
            }
            role.setName(request.getName());
        }

        if(request.getDescription() != null && !request.getDescription().equals(role.getDescription())) {
            role.setDescription(request.getDescription());
        }

        var updatedRole = roleRepository.save(role);
        return RoleResponseDTO.fromRole(updatedRole);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponseDTO> getRoles() {
        return roleRepository.findAll().stream()
                .map(RoleResponseDTO::fromRole)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteRoleById(Long id) {
            var role = roleRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Role not found with id: " + id));

            // Check if any users have this role before deleting
        // To implement

        roleRepository.delete(role);
    }

    @Override
    public RoleResponseDTO assignPermissionsToRole(Long roleId, Set<Long> permissionIds) {
        var role = roleRepository.findByIdWithPermissions(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found with id: " + roleId));

        var permissions = new HashSet<>(permissionRepository.findAllById(permissionIds));

        role.setPermissions(permissions);

        var updatedRole = roleRepository.save(role);
        return RoleResponseDTO.fromRole(updatedRole);

    }

    @Override
    public RoleResponseDTO deletePermissionsFromRole(Long roleId, Set<Long> permissionsIds) {
        var role = roleRepository.findByIdWithPermissions(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found with id: " + roleId));

        var permissionsToRemove = permissionRepository.findAllById(permissionsIds);

        permissionsToRemove.forEach(role.getPermissions()::remove);

        var updatedRole = roleRepository.save(role);
        return RoleResponseDTO.fromRole(updatedRole);
    }
}
