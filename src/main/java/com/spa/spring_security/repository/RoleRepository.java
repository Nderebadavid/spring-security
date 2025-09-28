package com.spa.spring_security.repository;


import com.spa.spring_security.model.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);

    boolean existsByName(String name);

    @Query("""
            SELECT r FROM Role r JOIN FETCH r.permissions WHERE r.name=:name
            """)
    Optional<Role> findByNameWithPermissions(String name);

    @Query("""
            SELECT r FROM Role r JOIN FETCH r.permissions WHERE r.id=:id
            """)
    Optional<Role> findByIdWithPermissions(long id);

}
