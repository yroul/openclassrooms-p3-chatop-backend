package com.openclassrooms.chatop.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.openclassrooms.chatop.model.DTO.UserDTO;
import com.openclassrooms.chatop.model.DTO.UserRegistrationDTO;
import com.openclassrooms.chatop.model.Response.RegisterLoginResponse;
import com.openclassrooms.chatop.model.User;
import com.openclassrooms.chatop.service.AuthService;
import com.openclassrooms.chatop.service.JWTService;

import jakarta.validation.Valid;



@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    private final JWTService jwtService;
    public AuthController(AuthService authService,JWTService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping(path="/login", consumes="application/json")
    public RegisterLoginResponse login(@Valid @RequestBody UserDTO userLogin) {
        
            User existingUser = authService.verifyLoginPassword(userLogin);
        
            String jwt = this.jwtService.generateToken(existingUser.getId().toString());
            return new RegisterLoginResponse(jwt);
       
    }


    @PostMapping(path="/register", consumes="application/json")    
    public RegisterLoginResponse register(@Valid @RequestBody UserRegistrationDTO newUser) throws Exception{
        
        User user = this.authService.createNewUser(newUser);
        String jwt = this.jwtService.generateToken(user.getId().toString());
        return new RegisterLoginResponse(jwt);

    }
    
}
