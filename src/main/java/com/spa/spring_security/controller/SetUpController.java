package com.spa.spring_security.controller;


import com.spa.spring_security.model.dto.ApiResponse;
import com.spa.spring_security.model.entity.Permission;
import com.spa.spring_security.model.entity.Role;
import com.spa.spring_security.model.entity.User;
import com.spa.spring_security.repository.PermissionRepository;
import com.spa.spring_security.repository.RoleRepository;
import com.spa.spring_security.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@RestController
@RequestMapping("/setup")
public class SetUpController {


    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public SetUpController(UserRepository userRepository, RoleRepository roleRepository, PermissionRepository permissionRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/initial")
    public ResponseEntity<ApiResponse<String>> initialSetup() {
        // check if the setup is already done
        if (userRepository.count() > 0 && roleRepository.count() > 0 ) {
            return ResponseEntity.ok(ApiResponse.success("Setup already completed", null));
        }

        try {
            createInitialData();
            return ResponseEntity.ok(ApiResponse.success("Setup completed successfully!, Admin, manager user created", null));
        }catch (Exception e){
            return ResponseEntity.ok(ApiResponse.error("initial setup failed!", e.getMessage()));
        }
    }




    private void createInitialData() {
       var permissions = createPermissions();

       var roles = createRoles(permissions);

       createAdminUser(roles);
       createManagerUser(roles);
    }


    private List<Permission> createPermissions() {
        var permissions = List.of(
                new Permission("USER_READ", "Read user information"),
                new Permission("USER_WRITE", "Create/update users"),
                new Permission("USER_DELETE", "Delete users"),
                new Permission("TASK_READ", "Read tasks"),
                new Permission("TASK_WRITE", "Create/update tasks"),
                new Permission("TASK_DELETE", "Delete tasks"),
                new Permission("TASK_ASSIGN", "Assign tasks"),
                new Permission("ROLE_READ", "Read roles"),
                new Permission("ROLE_WRITE", "Create/update roles"),
                new Permission("ROLE_DELETE", "Delete roles"),
                new Permission("PERMISSION_READ", "Read permissions"),
                new Permission("PERMISSION_WRITE", "Create/update permissions"),
                new Permission("PERMISSION_DELETE", "Delete permissions"),
                new Permission("REPORT_VIEW", "View reports"),
                new Permission("SYSTEM_ADMIN", "Full system administration")
        );
        return permissionRepository.saveAll(permissions);
    }


    private List<Role> createRoles(List<Permission> permissions) {
        // Creating ADMIN role with all permissions
        var adminRole = new Role("ROLE_ADMIN", "System administrator with full access");
        adminRole.setPermissions(new HashSet<>(permissions)); // ✅ Initialize and set all permissions

        // Create MANAGER role with limited permissions
        var managerRole = new Role("ROLE_MANAGER", "System manager with extended access");
        managerRole.setPermissions(new HashSet<>()); // ✅ Initialize empty set

        managerRole.addPermission(findPermission(permissions, "USER_READ"));
        managerRole.addPermission(findPermission(permissions, "TASK_READ"));
        managerRole.addPermission(findPermission(permissions, "TASK_WRITE"));
        managerRole.addPermission(findPermission(permissions, "TASK_DELETE"));
        managerRole.addPermission(findPermission(permissions, "TASK_ASSIGN"));
        managerRole.addPermission(findPermission(permissions, "REPORT_VIEW"));

        // Create USER role with basic permissions
        var userRole = new Role("ROLE_USER", "System user with basic access");
        userRole.setPermissions(new HashSet<>()); // ✅ Initialize empty set

        userRole.addPermission(findPermission(permissions, "TASK_READ"));
        userRole.addPermission(findPermission(permissions, "TASK_WRITE"));
        userRole.addPermission(findPermission(permissions, "TASK_DELETE"));

        return roleRepository.saveAll(List.of(userRole, adminRole, managerRole));
    }

    private void createAdminUser(List<Role> roles) {
        // Check if admin user already exists
        if(userRepository.findByEmail("admin@taskmanager.com").isPresent()) {
            return;
        };

        var adminRole = findRole(roles, "ROLE_ADMIN");

        var adminUser = User.builder()
                .username("admin")
                .email("admin@taskmanager.com")
                .password(passwordEncoder.encode("admin123"))
                .firstName("System")
                .lastName("Administrator")
                .enabled(true)
                .build();

        adminUser.addRole(adminRole);
        userRepository.save(adminUser);
    }

    private void createManagerUser(List<Role> roles) {
        if(userRepository.findByEmail("manager@taskmanager.com").isPresent()) {
            return;
        };
        var adminRole = findRole(roles, "ROLE_MANAGER");

        var adminUser = User.builder()
                .username("manager")
                .email("manager@taskmanager.com")
                .password(passwordEncoder.encode("manager123"))
                .firstName("System")
                .lastName("Manager")
                .enabled(true)
                .build();

        adminUser.addRole(adminRole);
        userRepository.save(adminUser);
    }

    private Permission findPermission(List<Permission> permissions, String permissionName) {
        return  permissions.stream()
                .filter(p -> p.getName().equals(permissionName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Permission not found: " + permissionName));
    }

    private Role findRole(List<Role> roles, String roleName) {
        return roles.stream()
                .filter(r -> r.getName().equals(roleName))
                .findFirst()
                .orElseThrow(()-> new RuntimeException("Role not found: " + roleName));
    }


    @GetMapping("/reset")
    public ResponseEntity<ApiResponse<String>> reset() {
        try {
            userRepository.deleteAll();
            roleRepository.deleteAll();
            permissionRepository.deleteAll();

            return ResponseEntity.ok(ApiResponse.success("Reset completed successfully", null));
        }catch (Exception e){
            return ResponseEntity.ok(ApiResponse.error("reset failed!", e.getMessage()));
        }
    }
}
