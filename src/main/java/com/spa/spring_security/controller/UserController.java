package com.spa.spring_security.controller;


import com.spa.spring_security.model.dto.ApiResponse;
import com.spa.spring_security.model.dto.RoleIdsRequestDTO;
import com.spa.spring_security.model.dto.RoleRequestDTO;
import com.spa.spring_security.model.dto.UserResponseDTO;
import com.spa.spring_security.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/users")
@Tag(name = "User Management", description = "APIs for user operations - registration, profile management, etc.")
@SecurityRequirement(name="bearerAuth")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getMyProfile(){
        var user = userService.getCurrentUser();

        return ResponseEntity.ok(ApiResponse.success("User profile retrieved successfully", user));
    }


    @GetMapping("/username")
    @PreAuthorize("hasAuthority('USER_READ') or #username == authentication.name")
    @Operation(summary = "Get user by username, email in this case")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getUserByUsername(@RequestParam String username){
        var user = userService.findUserByEmail(username);
        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", user));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('USER_DELETE')")
    @Operation(summary = "Delete user (Admin with USER_DELETE permission)")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully", null));
    }


    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_READ')")
    @Operation(summary = "Get all users")
    public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getAllUsers(){
        return  ResponseEntity.ok(ApiResponse.success("Users retrieved  successfully", userService.getUsersWithRoles()));
    }



    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_READ') or #id == authentication.principal.id")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getUserById(@PathVariable long id){
        return ResponseEntity.ok(ApiResponse.success("User retrived successfully", userService.getUserWithRoles(id)));
    }

    @PostMapping("/{userId}/roles")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('USER_WRITE')")
    @Operation(summary = "Assign roles to user")
    public ResponseEntity<ApiResponse<UserResponseDTO>> assignRolesToUser(@PathVariable long userId, @RequestBody RoleIdsRequestDTO request){
        var user = userService.assignRolesToUser(userId, request);
        return ResponseEntity.ok(ApiResponse.success("User assigned successfully", user));
    }

    @DeleteMapping("/{userId}/roles")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('USER_WRITE')")
    @Operation(summary = "Remove roles from user")
    public ResponseEntity<ApiResponse<UserResponseDTO>> removeRolesFromUser(@PathVariable long userId, @RequestBody Set<Long> roleIds){
        var user = userService.removeRolesFromUser(userId, roleIds);
        return ResponseEntity.ok(ApiResponse.success("User removed successfully", user));
    }

}
