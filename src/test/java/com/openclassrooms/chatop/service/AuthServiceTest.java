package com.openclassrooms.chatop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.openclassrooms.chatop.exception.LoginFailedException;
import com.openclassrooms.chatop.model.User;
import com.openclassrooms.chatop.model.DTO.UserDTO;
import com.openclassrooms.chatop.model.DTO.UserRegistrationDTO;
import com.openclassrooms.chatop.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder);
    }

    @Test
    void verifyLoginPassword_shouldThrowWhenEmailIsUnknown() {
        UserDTO userDTO = new UserDTO();
        userDTO.setEmail("unknown@example.com");
        userDTO.setPassword("password123");

        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        assertThrows(LoginFailedException.class, () -> authService.verifyLoginPassword(userDTO));
        verify(passwordEncoder, never()).matches(any(), any());
    }

    @Test
    void verifyLoginPassword_shouldThrowWhenPasswordDoesNotMatch() {
        UserDTO userDTO = new UserDTO();
        userDTO.setEmail("john@example.com");
        userDTO.setPassword("wrong-password");

        User foundUser = new User("john@example.com", "John", "encoded-password");
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(foundUser));
        when(passwordEncoder.matches("wrong-password", "encoded-password")).thenReturn(false);

        assertThrows(LoginFailedException.class, () -> authService.verifyLoginPassword(userDTO));
    }

    @Test
    void verifyLoginPassword_shouldReturnUserWhenCredentialsAreValid() {
        UserDTO userDTO = new UserDTO();
        userDTO.setEmail("john@example.com");
        userDTO.setPassword("password123");

        User foundUser = new User("john@example.com", "John", "encoded-password");
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(foundUser));
        when(passwordEncoder.matches("password123", "encoded-password")).thenReturn(true);

        User result = authService.verifyLoginPassword(userDTO);

        assertSame(foundUser, result);
    }

    @Test
    void createNewUser_shouldThrowWhenEmailAlreadyExists() {
        UserRegistrationDTO newUser = new UserRegistrationDTO();
        newUser.setEmail("john@example.com");
        newUser.setName("John");
        newUser.setPassword("password123");

        when(userRepository.findByEmail("john@example.com"))
                .thenReturn(Optional.of(new User("john@example.com", "John", "encoded-password")));

        assertThrows(Exception.class, () -> authService.createNewUser(newUser));
        verify(userRepository, never()).save(any());
    }

    @Test
    void createNewUser_shouldEncodePasswordSetCreatedAtAndSaveUser() throws Exception {
        UserRegistrationDTO newUser = new UserRegistrationDTO();
        newUser.setEmail("john@example.com");
        newUser.setName("John");
        newUser.setPassword("password123");

        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(returnsFirstArg());

        User result = authService.createNewUser(newUser);

        verify(userRepository).save(any(User.class));
        assertEquals("john@example.com", result.getEmail());
        assertEquals("John", result.getName());
        assertEquals("encoded-password", result.getPassword());
        assertNotNull(result.getCreatedAt());
    }
}
