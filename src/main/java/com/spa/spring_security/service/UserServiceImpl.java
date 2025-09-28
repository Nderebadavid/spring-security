package com.spa.spring_security.service;


import com.spa.spring_security.model.dto.RoleIdsRequestDTO;
import com.spa.spring_security.model.dto.RoleRequestDTO;
import com.spa.spring_security.model.dto.UserRegistrationDTO;
import com.spa.spring_security.model.dto.UserResponseDTO;
import com.spa.spring_security.model.entity.User;
import com.spa.spring_security.repository.RoleRepository;
import com.spa.spring_security.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserServiceImpl implements   UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

   @Autowired
    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User registerUser(UserRegistrationDTO userRegistrationDTO) {
        if (userRepository.existsByEmail(userRegistrationDTO.getEmail())) throw new RuntimeException("Email already exists" + userRegistrationDTO.getEmail());

        var user =User.builder()
                .username(userRegistrationDTO.getUsername())
                .password(passwordEncoder.encode(userRegistrationDTO.getPassword()))
                .email(userRegistrationDTO.getEmail())
                .firstName(userRegistrationDTO.getFirstName())
                .lastName(userRegistrationDTO.getLastName())
                .build();


        // Assign default ROLE_USER to new users
        var userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("Role not found"));
        user.addRole(userRole);

        return userRepository.save(user);
    }

    @Override
    public UserResponseDTO getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        var username = authentication.getName();
        var user = userRepository.findByEmailWithRolesAndPermissions(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found" + username));

        return toUserDTO(user);
    }

    @Override
    public UserResponseDTO findUserByEmail(String email) {
        var user = userRepository.findByEmailWithRolesAndPermissions(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found" + email));
        return toUserDTO(user);
    }

    @Override
    public UserResponseDTO updateUser(Long id, User userDetails) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found" + id));

        if (userDetails.getFirstName() != null) user.setFirstName(userDetails.getFirstName());
        if (userDetails.getLastName() != null) user.setLastName(userDetails.getLastName());
        if (userDetails.getEmail() != null && !userDetails.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(user.getEmail())) {
                throw new RuntimeException("Email already exists" + user.getEmail());
            }
            user.setEmail(userDetails.getEmail());
        }

        var updatedUser = userRepository.save(user);
        return toUserDTO(updatedUser);
    }

    @Override
    public void deleteUser(Long id) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found" + id));
        userRepository.delete(user);
    }

    @Override
    public UserResponseDTO toUserDTO(User user) {
        return UserResponseDTO.fromUser(user);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var user = userRepository.findByEmailWithRolesAndPermissions(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found>>>>>> " + username));


        log.info("user-------=============>>>>> {}", user.toString());
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                user.isEnabled(),
                true,true,true,
                getAuthorities(user)
        );
    }

    private Collection<? extends GrantedAuthority> getAuthorities(User user) {
        Set<GrantedAuthority> authorities = new HashSet<>();

        user.getRoles().forEach(role -> {

            // Adding the role (required for hasRole) to work
            authorities.add(new SimpleGrantedAuthority(role.getName()));

            // Adding all permissions from this role
            role.getPermissions().forEach(permission -> authorities.add(new SimpleGrantedAuthority(permission.getName())));
        });

        return authorities;
    }


    @Override
    public UserResponseDTO assignRolesToUser(Long id, RoleIdsRequestDTO request) {
        var user = userRepository.findByIdWithRolesAndPermissions(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found" + id));

        var roles = new HashSet<>(roleRepository.findAllById(request.getRoleIds()));

        user.getRoles().addAll(roles);

        var  updatedUser = userRepository.save(user);
        return toUserDTO(updatedUser);
    }

    @Override
    public UserResponseDTO removeRolesFromUser(Long id, Set<Long> roleIds) {
        var user = userRepository.findByIdWithRolesAndPermissions(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found" + id));

        var rolesToRemove = new HashSet<>(roleRepository.findAllById(roleIds));
        user.getRoles().removeAll(rolesToRemove);

        var  updatedUser = userRepository.save(user);
        return toUserDTO(updatedUser);
    }

    @Override
    public UserResponseDTO getUserWithRoles(Long userId) {
       var user = userRepository.findByIdWithRolesAndPermissions(userId)
               .orElseThrow(() -> new UsernameNotFoundException("User not found" + userId));

       return toUserDTO(user);
    }

    @Override
    public List<UserResponseDTO> getUsersWithRoles() {
        return userRepository.findAll().stream()
                .map(UserResponseDTO::fromUser)
                .collect(Collectors.toList());
    }
}
