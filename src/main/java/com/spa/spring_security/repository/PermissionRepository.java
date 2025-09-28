package com.spa.spring_security.repository;


import com.spa.spring_security.model.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
    Optional<Permission>  findByName(String name);
    boolean existsByName(String name);
}
