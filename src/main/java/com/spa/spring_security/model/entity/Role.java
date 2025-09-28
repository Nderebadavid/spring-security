package com.spa.spring_security.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name; // e.g., "ROLE_ADMIN", "ROLE_USER"

    private String description;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "role_permissions",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    @Builder.Default
    private Set<Permission> permissions = new HashSet<>(); // ✅ Initialize here

    public Role(String name) {
        this.name = name;
        this.permissions = new HashSet<>(); // ✅ Initialize in constructor
    }

    public Role(String name, String description) {
        this.name = name;
        this.description = description;
        this.permissions = new HashSet<>(); // ✅ Initialize in constructor
    }

    public Role(String name, String description, Set<Permission> permissions) {
        this.name = name;
        this.description = description;
        this.permissions = permissions != null ? permissions : new HashSet<>(); // ✅ Safe initialization
    }

    public void addPermission(Permission permission) {
        if (this.permissions == null) {
            this.permissions = new HashSet<>(); // ✅ Extra safety check
        }
        this.permissions.add(permission);
    }

    // ✅ Add this method for adding multiple permissions
    public void addPermissions(Set<Permission> permissions) {
        if (this.permissions == null) {
            this.permissions = new HashSet<>();
        }
        this.permissions.addAll(permissions);
    }
}