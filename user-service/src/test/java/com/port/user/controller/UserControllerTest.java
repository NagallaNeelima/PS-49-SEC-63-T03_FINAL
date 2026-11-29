
package com.port.user.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.Map;

import com.port.user.dto.RegisterRequest;
import com.port.user.entity.User;
import com.port.user.repository.UserRepository;
import com.port.user.security.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private RegisterController registerController;

    @InjectMocks
    private AuthController authController;

    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setUsername("student1");
        registerRequest.setPassword("password123");
    }

    // 1. Successful registration
    @Test
    void testRegisterSuccess() {
        when(userRepository.existsByUsername("student1"))
                .thenReturn(false);
        when(passwordEncoder.encode("password123"))
                .thenReturn("encryptedPassword");

        ResponseEntity<?> response =
                registerController.register(registerRequest);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody())
                .isEqualTo("User registered successfully");

        verify(userRepository).save(any(User.class));
    }

    // 2. Duplicate username
    @Test
    void testRegisterDuplicateUsername() {
        when(userRepository.existsByUsername("student1"))
                .thenReturn(true);

        ResponseEntity<?> response =
                registerController.register(registerRequest);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody())
                .isEqualTo("Username already exists");

        verify(userRepository, never()).save(any(User.class));
    }

    // 3. Empty username
    @Test
    void testRegisterEmptyUsername() {
        registerRequest.setUsername("");

        ResponseEntity<?> response =
                registerController.register(registerRequest);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        verify(userRepository, never()).save(any(User.class));
    }

    // 4. Empty password
    @Test
    void testRegisterEmptyPassword() {
        registerRequest.setPassword("");

        ResponseEntity<?> response =
                registerController.register(registerRequest);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        verify(userRepository, never()).save(any(User.class));
    }

    // 5. Successful login
    @Test
    void testLoginSuccess() {
        User user = new User();
        user.setUsername("student1");
        user.setPassword("encryptedPassword");
        user.setRole("USER");

        when(userRepository.findByUsername("student1"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encryptedPassword"))
                .thenReturn(true);
        when(jwtService.generateToken("student1", "USER"))
                .thenReturn("sample.jwt.token");

        User loginRequest = new User();
        loginRequest.setUsername("student1");
        loginRequest.setPassword("password123");

        ResponseEntity<?> response =
                authController.login(loginRequest);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.get("username")).isEqualTo("student1");
        assertThat(body.get("role")).isEqualTo("USER");
        assertThat(body.get("token")).isEqualTo("sample.jwt.token");
    }

    // 6. Login with unknown username
    @Test
    void testLoginUnknownUsername() {
        when(userRepository.findByUsername("unknown"))
                .thenReturn(Optional.empty());

        User loginRequest = new User();
        loginRequest.setUsername("unknown");
        loginRequest.setPassword("password123");

        ResponseEntity<?> response =
                authController.login(loginRequest);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    // 7. Login with wrong password
    @Test
    void testLoginWrongPassword() {
        User user = new User();
        user.setUsername("student1");
        user.setPassword("encryptedPassword");

        when(userRepository.findByUsername("student1"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPassword", "encryptedPassword"))
                .thenReturn(false);

        User loginRequest = new User();
        loginRequest.setUsername("student1");
        loginRequest.setPassword("wrongPassword");

        ResponseEntity<?> response =
                authController.login(loginRequest);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);

        verify(jwtService, never()).generateToken(anyString(), anyString());
    }
}
