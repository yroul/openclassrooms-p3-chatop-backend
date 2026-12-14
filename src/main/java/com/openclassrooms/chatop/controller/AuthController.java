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

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping(path = "/login", consumes = "application/json")
    public RegisterLoginResponse login(@Valid @RequestBody UserDTO userLogin) {
        return this.authService.login(userLogin);
    }

    @PostMapping(path = "/register", consumes = "application/json")
    public RegisterLoginResponse register(@Valid @RequestBody UserRegistrationDTO newUser) throws Exception {
        return this.authService.register(newUser);
    }

    @GetMapping(path = "/me")
    public UserMeDTO getCurrentLoggedInUser(@CurrentSecurityContext(expression = "authentication") Authentication authentication) {
        //authentication.getName() return the subject from the JWT
        return this.authService.getCurrentUser(authentication.getName());
    }

}
