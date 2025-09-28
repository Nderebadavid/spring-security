package com.spa.spring_security.service;


import com.spa.spring_security.model.dto.PermissionRequestDTO;
import com.spa.spring_security.model.dto.PermissionResponseDTO;
import com.spa.spring_security.model.entity.Permission;
import com.spa.spring_security.repository.PermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PermissionServiceImpl implements  PermissionService {

    private final PermissionRepository permissionRepository;


    @Autowired
    public PermissionServiceImpl(PermissionRepository permissionRepository) {
        this.permissionRepository = permissionRepository;
    }

    @Override
    public PermissionResponseDTO createPermission(PermissionRequestDTO permissionRequestDTO) {
        if (permissionRepository.existsByName(permissionRequestDTO.getName())) throw new RuntimeException("Permission already exists" + permissionRequestDTO.getName());

        var permission = Permission.builder()
                .name(permissionRequestDTO.getName())
                .description(permissionRequestDTO.getDescription())
                .build();

        var savedPermission = permissionRepository.save(permission);

        return PermissionResponseDTO.fromPermission(savedPermission);
    }

    @Override
    @Transactional(readOnly = true)
    public PermissionResponseDTO getPermissionById(Long id) {
        var permission   = permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Permission Not Found with id: "+id));

        return PermissionResponseDTO.fromPermission(permission);
    }

    @Override
    @Transactional(readOnly = true)
    public PermissionResponseDTO getPermissionByName(String name) {
        var permission   = permissionRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Permission Not Found with name: "+name));

        return PermissionResponseDTO.fromPermission(permission);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponseDTO> getAllPermissions() {
        return permissionRepository.findAll().stream()
                .map(PermissionResponseDTO::fromPermission)
                .collect(Collectors.toList());
    }

    @Override
    public PermissionResponseDTO updatePermission(Long id, PermissionRequestDTO permissionRequestDTO) {
        var permission  =  permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Permission Not Found with id: "+id));

        if(permissionRequestDTO.getName() != null && !permissionRequestDTO.getName().equals(permission.getName())) {
            if (permissionRepository.existsByName(permissionRequestDTO.getName()))  throw new RuntimeException("Permission already exists" + permissionRequestDTO.getName());
            permission.setName(permissionRequestDTO.getName());
        }

        if(permissionRequestDTO.getDescription() != null && !permissionRequestDTO.getDescription().equals(permission.getDescription())) {
            permission.setDescription(permissionRequestDTO.getDescription());
        }

        permissionRepository.save(permission);
        return PermissionResponseDTO.fromPermission(permission);
    }

    @Override
    public void deletePermissionById(Long id) {

        var permission = permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Permission Not Found with id: "+id));

        permissionRepository.delete(permission);

    }
}
