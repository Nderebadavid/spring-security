package com.spa.spring_security.controller;


import com.spa.spring_security.model.dto.ApiResponse;
import com.spa.spring_security.model.dto.PermissionRequestDTO;
import com.spa.spring_security.model.dto.PermissionResponseDTO;
import com.spa.spring_security.service.PermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/permissions")
@Tag(name = "Permission Management", description = "APIs for permission operations")
@SecurityRequirement(name = "bearerAuth")
public class PermissionController {

    private final PermissionService permissionService;


    @Autowired
    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('USER_WRITE')")
    @Operation(summary = "Create a new permission")
    public ResponseEntity<ApiResponse<PermissionResponseDTO>> createPermission(@RequestBody PermissionRequestDTO permissionRequestDTO) {

        var permission =  permissionService.createPermission(permissionRequestDTO);

        return  ResponseEntity.ok(ApiResponse.success("Permission created successfully", permission));

    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_READ')")
    @Operation(summary = "Get all permissions")
    public ResponseEntity<ApiResponse<List<PermissionResponseDTO>>> getAllPermissions() {
        return ResponseEntity.ok(ApiResponse.success("Permissions retrieved successfully", permissionService.getAllPermissions()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_READ')")
    @Operation(summary = "Get permission by ID")
    public ResponseEntity<ApiResponse<PermissionResponseDTO>> getPermissionById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Permission retrieved successfully", permissionService.getPermissionById(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('USER_WRITE')")
    @Operation(summary = "Update permission")
    public ResponseEntity<ApiResponse<PermissionResponseDTO>> updatePermission(@PathVariable Long id, @RequestBody PermissionRequestDTO permissionRequestDTO) {
        var permission = permissionService.updatePermission(id, permissionRequestDTO);
        return  ResponseEntity.ok(ApiResponse.success("Permission updated successfully", permission));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('USER_DELETE')")
    @Operation(summary = "Delete permission")
    public ResponseEntity<ApiResponse<String>> deletePermission(@PathVariable Long id){
        return ResponseEntity.ok(ApiResponse.success("Permission deleted successfully", null));
    }

}
