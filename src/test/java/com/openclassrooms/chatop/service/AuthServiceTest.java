package com.openclassrooms.chatop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.openclassrooms.chatop.exception.LoginFailedException;
import com.openclassrooms.chatop.model.DTO.UserDTO;
import com.openclassrooms.chatop.model.DTO.UserMeDTO;
import com.openclassrooms.chatop.model.DTO.UserRegistrationDTO;
import com.openclassrooms.chatop.model.Response.RegisterLoginResponse;
import com.openclassrooms.chatop.model.User;
import com.openclassrooms.chatop.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JWTService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void login_shouldThrowWhenEmailIsUnknown() {
        UserDTO userDTO = new UserDTO();
        userDTO.setEmail("unknown@example.com");
        userDTO.setPassword("password123");

        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        assertThrows(LoginFailedException.class, () -> authService.login(userDTO));
        verify(passwordEncoder, never()).matches(any(), any());
        verify(jwtService, never()).generateToken(any(String.class));
    }

    @Test
    void login_shouldThrowWhenPasswordDoesNotMatch() {
        UserDTO userDTO = new UserDTO();
        userDTO.setEmail("john@example.com");
        userDTO.setPassword("wrong-password");

        User foundUser = new User("john@example.com", "John", "encoded-password");
        foundUser.setId(1);
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(foundUser));
        when(passwordEncoder.matches("wrong-password", "encoded-password")).thenReturn(false);

        assertThrows(LoginFailedException.class, () -> authService.login(userDTO));
        verify(jwtService, never()).generateToken(any(String.class));
    }

    @Test
    void login_shouldReturnTokenWhenCredentialsAreValid() {
        UserDTO userDTO = new UserDTO();
        userDTO.setEmail("john@example.com");
        userDTO.setPassword("password123");

        User foundUser = new User("john@example.com", "John", "encoded-password");
        foundUser.setId(1);
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(foundUser));
        when(passwordEncoder.matches("password123", "encoded-password")).thenReturn(true);
        when(jwtService.generateToken("1")).thenReturn("jwt-token");

        RegisterLoginResponse result = authService.login(userDTO);

        assertEquals("jwt-token", result.getToken());
    }

    @Test
    void register_shouldThrowWhenEmailAlreadyExists() {
        UserRegistrationDTO newUser = new UserRegistrationDTO();
        newUser.setEmail("john@example.com");
        newUser.setName("John");
        newUser.setPassword("password123");

        when(userRepository.findByEmail("john@example.com"))
                .thenReturn(Optional.of(new User("john@example.com", "John", "encoded-password")));

        assertThrows(IllegalArgumentException.class, () -> authService.register(newUser));
        verify(userRepository, never()).save(any());
        verify(jwtService, never()).generateToken(any(String.class));
    }

    @Test
    void register_shouldEncodePasswordSetCreatedAtSaveUserAndReturnToken() {
        UserRegistrationDTO newUser = new UserRegistrationDTO();
        newUser.setEmail("john@example.com");
        newUser.setName("John");
        newUser.setPassword("password123");

        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(1);
            return saved;
        });
        when(jwtService.generateToken("1")).thenReturn("jwt-token");

        RegisterLoginResponse result = authService.register(newUser);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertNotNull(captor.getValue().getCreatedAt());
        assertNotNull(captor.getValue().getUpdatedAt());
        assertEquals("jwt-token", result.getToken());
    }

    @Test
    void getCurrentUser_shouldReturnUserMeDTO() {
        String jwtSubject = "1";
        Date createdAt = new Date();
        Date updatedAt = new Date();

        User user = new User("john@example.com", "John", "encoded-password");
        user.setId(1);
        user.setCreatedAt(createdAt);
        user.setUpdatedAt(updatedAt);

        when(userRepository.findById(1)).thenReturn(Optional.of(user));
        UserMeDTO result = authService.getCurrentUser(jwtSubject);

        assertEquals(1, result.getId());
        assertEquals("John", result.getName());
        assertEquals("john@example.com", result.getEmail());
        assertEquals(createdAt, result.getCreatedAt());
        assertEquals(updatedAt, result.getUpdatedAt());
        assertNotNull(result);
    }
}
