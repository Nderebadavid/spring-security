package com.spa.spring_security.controller;


import com.spa.spring_security.model.dto.ApiResponse;
import com.spa.spring_security.model.dto.RoleRequestDTO;
import com.spa.spring_security.model.dto.RoleResponseDTO;
import com.spa.spring_security.repository.RoleRepository;
import com.spa.spring_security.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/roles")
@Tag(name="Role management", description = "API's for the roles operations")
@SecurityRequirement(name = "bearerAuth")
public class RoleController {

    private final RoleService roleService;

    @Autowired
    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }


    @PostMapping
    @PreAuthorize("hasRole('Admin') and hasAuthority('USER_WRITE')")
    @Operation(summary = "Create a new role")
    public ResponseEntity<ApiResponse<RoleResponseDTO>> createRole (@Valid @RequestBody RoleRequestDTO roleRequestDTO) {
        var role = roleService.createRole(roleRequestDTO);

        return ResponseEntity.ok(ApiResponse.success("Role created successfully", role));
    }


    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_READ')")
    @Operation(summary = "Get role by ID")
    public ResponseEntity<ApiResponse<RoleResponseDTO>> getRoleById (@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Role retrieved successfully", roleService.getRoleById(id)));
    }

    @GetMapping("/name/{name}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_READ')")
    @Operation(summary = "Get role by name")
    public ResponseEntity<ApiResponse<RoleResponseDTO>> getRoleByName(@PathVariable String name) {
        return ResponseEntity.ok(ApiResponse.success("Role retrieved successfully", roleService.getRoleByName(name)));
    }

    @GetMapping("/")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_READ')")
    @Operation(summary = "Get All roles")
    public ResponseEntity<ApiResponse<List<RoleResponseDTO>>> getAllRoles() {
        return ResponseEntity.ok(ApiResponse.success("Role retrieved successfully", roleService.getRoles()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('USER_WRITEE')")
    @Operation(summary = "Update role")
    public ResponseEntity<ApiResponse<RoleResponseDTO>> updateRole(
            @PathVariable Long id, @Valid @RequestBody RoleRequestDTO roleRequest) {
        var role = roleService.updateRole(id, roleRequest);
        return ResponseEntity.ok(ApiResponse.success("Role updated successfully", role));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('USER_DELETE')")
    @Operation(summary = "Delete role")
    public ResponseEntity<ApiResponse<String>> deleteRole(@PathVariable Long id) {
        // To implement
        return ResponseEntity.ok(ApiResponse.success("Role deleted successfully", null));
    }

    @PostMapping("/{roleId}/permissions")
    @PreAuthorize("hasRole('MANAGER') and hasAuthority('USER_WRITE')")
    @Operation(summary = "Assign permissions to role")
    public ResponseEntity<ApiResponse<RoleResponseDTO>> assignPermissionsToRole(
            @PathVariable Long roleId, @RequestBody Set<Long> permissionIds) {
        var role = roleService.assignPermissionsToRole(roleId, permissionIds);
        return ResponseEntity.ok(ApiResponse.success("Permissions assigned to role successfully", role));
    }

    @DeleteMapping("/{roleId}/permissions")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('USER_WRITE')")
    @Operation(summary = "Remove permissions from role")
    public ResponseEntity<ApiResponse<RoleResponseDTO>> removePermissionsFromRole(
            @PathVariable Long roleId, @RequestBody Set<Long> permissionIds) {
        var role = roleService.deletePermissionsFromRole(roleId, permissionIds);
        return ResponseEntity.ok(ApiResponse.success("Permissions removed from role successfully", role));
    }

}
