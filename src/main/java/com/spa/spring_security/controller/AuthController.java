package com.spa.spring_security.controller;

import com.spa.spring_security.model.dto.*;
import com.spa.spring_security.security.JwtUtil;
import com.spa.spring_security.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Authentication Endpoints")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;


    @PostMapping("/login")
    @Operation(summary = "Authenticate user and return JWT token")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody AuthRequest authRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
        );

        var userDetails = userService.loadUserByUsername(authRequest.getUsername());
        var jwt =  jwtUtil.generateToken(userDetails);

        var AuthResponse = new AuthResponse(jwt, jwtUtil.getExpirationTime(),authRequest.getUsername());

        return ResponseEntity.ok(ApiResponse.success("login successful", AuthResponse));
    }


    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody UserRegistrationDTO registrationDTO) {
        var registeredUser = userService.registerUser(registrationDTO);
        var userDetails = userService.loadUserByUsername(registrationDTO.getEmail());
        var jwt = jwtUtil.generateToken(userDetails);

        var authResponse = new AuthResponse(jwt, jwtUtil.getExpirationTime(),registrationDTO.getUsername());

        return ResponseEntity.ok(ApiResponse.success("user registration successful", authResponse));
    }


    @PostMapping("/me")
    @Operation(summary = "Get current user information")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getCurrentUser() {
        var userDetails = userService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", userDetails));
    }
}