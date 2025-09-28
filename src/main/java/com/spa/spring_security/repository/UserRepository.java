package com.spa.spring_security.repository;


import com.spa.spring_security.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByUsername(String name);

    @Query("""
            SELECT u FROM User u LEFT JOIN FETCH u.roles r LEFT JOIN FETCH r.permissions WHERE u.email=:email
            """)
    Optional<User> findByEmailWithRolesAndPermissions(@Param("email") String email);


    @Query("""
            SELECT u FROM User u LEFT JOIN FETCH u.roles r LEFT JOIN FETCH r.permissions WHERE u.id = :id
            """)
    Optional<User> findByIdWithRolesAndPermissions(@Param("id") Long id);

}
