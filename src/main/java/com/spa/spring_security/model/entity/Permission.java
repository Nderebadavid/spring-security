package com.spa.spring_security.model.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;


@Entity
@Table(name = "permissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;   // e.g ""TASK_READ", "TASK_WRITE", "USER_DELETE"

    private String description;

    private LocalDateTime createdAt;

    public  Permission(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public Permission(String name){
        this.name = name;
        this.description = "";
    }
}
