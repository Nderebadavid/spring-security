package com.spa.spring_security.model.dto;


import lombok.Data;
import java.util.Set;

@Data
public class RoleIdsRequestDTO {
    private Set<Long> roleIds;
}
