package com.openclassrooms.chatop.service;

import java.util.Date;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.openclassrooms.chatop.model.DTO.UserDTO;
import com.openclassrooms.chatop.model.DTO.UserRegistrationDTO;
import com.openclassrooms.chatop.exception.LoginFailedException;
import com.openclassrooms.chatop.model.User;
import com.openclassrooms.chatop.repository.UserRepository;

@Service
public class AuthService {
    private final UserRepository userRepo;
    private final PasswordEncoder pwdEncoder;

    public AuthService(UserRepository userRepo, PasswordEncoder passwordEncoder){
        this.userRepo = userRepo;
        this.pwdEncoder = passwordEncoder;
    }

    /**
     * 
     * As I have specifics exception handler in GlobalExceptionHandler i can throw a specific exception like below
     * it will be catched by the specific handler matching the exception class
     * I don't need "throws XXXX" as the LoginFailedException extends RuntimeException -> clearer code in service
     */
    public User verifyLoginPassword(UserDTO userDTO) {
        Optional<User> foundUser = this.userRepo.findByEmail(userDTO.getEmail());
        if(!foundUser.isPresent()) {
            System.out.println("Login failed: email " + userDTO.getEmail() + " is unknown");
            throw new LoginFailedException();
        }
        if(this.pwdEncoder.matches(userDTO.getPassword(),foundUser.get().getPassword())) {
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
    public User createNewUser(UserRegistrationDTO newUser) throws Exception {
        Optional<User> alreadyExistingUser = this.userRepo.findByEmail(newUser.getEmail());
        if(alreadyExistingUser.isPresent()) {
            System.out.println("Register failed: email " + newUser.getEmail() + " already exists");
            throw new Exception("Register failed: email \" + newUser.getEmail() + \" already exists");
            //new RegisterUserException();
        }

        User user = new User(newUser.getEmail(),newUser.getName(),pwdEncoder.encode(newUser.getPassword()));
        user.setCreatedAt(new Date());
        return userRepo.save(user);

    }
}
