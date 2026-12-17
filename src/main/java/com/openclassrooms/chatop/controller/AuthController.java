package com.openclassrooms.chatop.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.openclassrooms.chatop.model.DTO.UserDTO;
import com.openclassrooms.chatop.model.DTO.UserMeDTO;
import com.openclassrooms.chatop.model.DTO.UserRegistrationDTO;
import com.openclassrooms.chatop.model.Response.RegisterLoginResponse;
import com.openclassrooms.chatop.service.AuthService;
import com.openclassrooms.chatop.service.UserService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    /** Authenticates a user and returns a signed JWT token. */
    @Operation(summary = "Authenticate user and return JWT")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "JWT token returned"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    @PostMapping(path = "/login", consumes = "application/json")
    public RegisterLoginResponse login(@Valid @RequestBody UserDTO userLogin) {
        return this.authService.login(userLogin);
    }

    /** Registers a new user and returns a signed JWT token. */
    @Operation(summary = "Register a new user and return JWT")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User registered and JWT token returned"),
            @ApiResponse(responseCode = "400", description = "Invalid request or email already exists")
    })
    @PostMapping(path = "/register", consumes = "application/json")
    public RegisterLoginResponse register(@Valid @RequestBody UserRegistrationDTO newUser) {
        return this.authService.register(newUser);
    }

    /** Returns the profile of the currently authenticated user. */
    @Operation(summary = "Get current authenticated user")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Current user details"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping(path = "/me")
    public UserMeDTO getCurrentLoggedInUser(@CurrentSecurityContext(expression = "authentication") Authentication authentication) {
        //authentication.getName() return the subject from the JWT
        return this.userService.getUserById(Integer.parseInt(authentication.getName(), 10));
    }

}
