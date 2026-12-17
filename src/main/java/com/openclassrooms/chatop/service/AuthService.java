package com.openclassrooms.chatop.service;

import java.util.Date;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.openclassrooms.chatop.exception.LoginFailedException;
import com.openclassrooms.chatop.exception.ResourceNotFoundException;
import com.openclassrooms.chatop.model.DTO.UserDTO;
import com.openclassrooms.chatop.model.DTO.UserMeDTO;
import com.openclassrooms.chatop.model.DTO.UserRegistrationDTO;
import com.openclassrooms.chatop.model.Response.RegisterLoginResponse;
import com.openclassrooms.chatop.model.User;
import com.openclassrooms.chatop.repository.UserRepository;

@Service
public class AuthService {
    private final UserRepository userRepo;
    private final PasswordEncoder pwdEncoder;
    private final JWTService jwtService;

    public AuthService(UserRepository userRepo, PasswordEncoder passwordEncoder, JWTService jwtService) {
        this.userRepo = userRepo;
        this.pwdEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public RegisterLoginResponse login(UserDTO userDTO) {
        User existingUser = this.verifyLoginPassword(userDTO);
        String jwt = this.jwtService.generateToken(existingUser.getId().toString());
        return new RegisterLoginResponse(jwt);
    }

    public RegisterLoginResponse register(UserRegistrationDTO newUser) {
        User user = this.createNewUser(newUser);
        String jwt = this.jwtService.generateToken(user.getId().toString());
        return new RegisterLoginResponse(jwt);
    }

    public UserMeDTO getCurrentUser(String subjectFromJWT) {
        User user = userRepo.findById(Integer.parseInt(subjectFromJWT))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + subjectFromJWT));
        return new UserMeDTO(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt(), user.getUpdatedAt());
    }

    private User verifyLoginPassword(UserDTO userDTO) {
        Optional<User> foundUser = this.userRepo.findByEmail(userDTO.getEmail());
        if (!foundUser.isPresent()) {
            throw new LoginFailedException();
        }
        if (this.pwdEncoder.matches(userDTO.getPassword(), foundUser.get().getPassword())) {
            return foundUser.get();
        }

        throw new LoginFailedException();
    }

    private User createNewUser(UserRegistrationDTO newUser) {
        Optional<User> alreadyExistingUser = this.userRepo.findByEmail(newUser.getEmail());
        if (alreadyExistingUser.isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        Date now = new Date();
        User user = new User(newUser.getEmail(), newUser.getName(), pwdEncoder.encode(newUser.getPassword()));
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        return userRepo.save(user);
    }

}
