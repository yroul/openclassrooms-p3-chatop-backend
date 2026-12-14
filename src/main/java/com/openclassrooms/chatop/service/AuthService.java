package com.openclassrooms.chatop.service;

import java.util.Date;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.openclassrooms.chatop.exception.LoginFailedException;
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

    public RegisterLoginResponse register(UserRegistrationDTO newUser) throws Exception {
        User user = this.createNewUser(newUser);
        String jwt = this.jwtService.generateToken(user.getId().toString());
        return new RegisterLoginResponse(jwt);
    }

    public UserMeDTO getCurrentUser(String authorizationHeader) {
        User user = this.getUserFromJWT(authorizationHeader);
        return new UserMeDTO(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt(), user.getUpdatedAt());
    }

    /**
     * 
     * As I have specifics exception handler in GlobalExceptionHandler i can throw a specific exception like below
     * it will be catched by the specific handler matching the exception class
     * I don't need "throws XXXX" as the LoginFailedException extends RuntimeException -> clearer code in service
     */
    private User verifyLoginPassword(UserDTO userDTO) {
        Optional<User> foundUser = this.userRepo.findByEmail(userDTO.getEmail());
        if (!foundUser.isPresent()) {
            System.out.println("Login failed: email " + userDTO.getEmail() + " is unknown");
            throw new LoginFailedException();
        }
        if (this.pwdEncoder.matches(userDTO.getPassword(), foundUser.get().getPassword())) {
            return foundUser.get();
        }

        System.out.println("Login failed: password mismatch");
        throw new LoginFailedException();
    }

    /**
     * 
     * As I have a generic exception handler in GlobalExceptionHandler i can throw a generic exception like below
     * it will be catched by the generic handler because no specific handler matching
     */
    private User createNewUser(UserRegistrationDTO newUser) throws Exception {
        Optional<User> alreadyExistingUser = this.userRepo.findByEmail(newUser.getEmail());
        if (alreadyExistingUser.isPresent()) {
            System.out.println("Register failed: email " + newUser.getEmail() + " already exists");
            throw new Exception("Register failed: email \" + newUser.getEmail() + \" already exists");
            //new RegisterUserException();
        }

        User user = new User(newUser.getEmail(), newUser.getName(), pwdEncoder.encode(newUser.getPassword()));
        user.setCreatedAt(new Date());
        return userRepo.save(user);
    }

    private User getUserFromJWT(String authorizationHeader) {
        // verify jwt is valid
        this.jwtService.verifyBearerToken(authorizationHeader);
        // retrive user id from jwt
        String userId = this.jwtService.getSubjectFromToken(authorizationHeader);
        // retrieve user from DB
        Optional<User> foundUser = userRepo.findById(Integer.parseInt(userId));
        return foundUser.orElseThrow();
    }

}
