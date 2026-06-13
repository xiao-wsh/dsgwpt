package com.md.basePlatform.service;

import com.md.basePlatform.config.JwtUtil;
import com.md.basePlatform.domain.User;
import com.md.basePlatform.domain.dto.LoginRequest;
import com.md.basePlatform.exception.BusinessException;
import com.md.basePlatform.repository.UserRepository;
import com.md.basePlatform.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserServiceImpl userService;

    private LoginRequest loginRequest;
    private User user;

    @BeforeEach
    void setUp() {
        loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("123456");

        user = new User("testuser", "encoded_password", "test@example.com", null);
    }

    @Test
    void should_return_token_when_login_with_valid_credentials() {
        when(userRepository.findByUsernameAndDeletedFalse("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "encoded_password")).thenReturn(true);
        when(jwtUtil.generateToken("testuser")).thenReturn("jwt_token_xxx");

        String token = userService.login(loginRequest);

        assertNotNull(token);
        assertEquals("jwt_token_xxx", token);
    }

    @Test
    void should_throw_exception_when_login_with_wrong_password() {
        when(userRepository.findByUsernameAndDeletedFalse("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "encoded_password")).thenReturn(false);

        assertThrows(BusinessException.class, () -> userService.login(loginRequest));
    }

    @Test
    void should_throw_exception_when_login_with_nonexistent_user() {
        when(userRepository.findByUsernameAndDeletedFalse("testuser")).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> userService.login(loginRequest));
    }
}
