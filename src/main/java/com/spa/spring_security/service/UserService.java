package com.spa.spring_security.service;


import com.spa.spring_security.model.dto.RoleIdsRequestDTO;
import com.spa.spring_security.model.dto.RoleRequestDTO;
import com.spa.spring_security.model.dto.UserRegistrationDTO;
import com.spa.spring_security.model.dto.UserResponseDTO;
import com.spa.spring_security.model.entity.Role;
import com.spa.spring_security.model.entity.User;
import lombok.extern.java.Log;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;
import java.util.Set;

public interface UserService extends UserDetailsService {
 User registerUser(UserRegistrationDTO userRegistrationDTO);

 UserResponseDTO getCurrentUser();

 UserResponseDTO findUserByEmail(String email);

 UserResponseDTO updateUser(Long id, User userDetails);

 void deleteUser(Long id);

 UserResponseDTO toUserDTO(User user);


 UserResponseDTO assignRolesToUser(Long id, RoleIdsRequestDTO request);
 UserResponseDTO removeRolesFromUser(Long id, Set<Long> roleIds);
 UserResponseDTO getUserWithRoles(Long userId);
 List<UserResponseDTO> getUsersWithRoles();
}
