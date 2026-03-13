package com.intellitask.application.service;

import com.intellitask.application.service.impl.AuthServiceImpl;
import com.intellitask.domain.model.Role;
import com.intellitask.domain.model.User;
import com.intellitask.domain.model.enums.AuthProvider;
import com.intellitask.domain.model.enums.UserStatus;
import com.intellitask.infrastructure.dto.auth.AuthResponse;
import com.intellitask.infrastructure.dto.auth.LoginRequest;
import com.intellitask.infrastructure.dto.auth.RegisterRequest;
import com.intellitask.infrastructure.exception.BusinessException;
import com.intellitask.infrastructure.repository.RoleRepository;
import com.intellitask.infrastructure.repository.UserProfileRepository;
import com.intellitask.infrastructure.repository.UserRepository;
import com.intellitask.infrastructure.repository.UserRoleRepository;
import com.intellitask.infrastructure.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService 单元测试")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserProfileRepository userProfileRepository;

    @Mock
    private UserRoleRepository userRoleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User testUser;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setUsername("test@example.com");
        registerRequest.setPassword("password123");
        registerRequest.setNickname("TestUser");
        registerRequest.setGrade("Grade 10");

        loginRequest = new LoginRequest();
        loginRequest.setUsername("test@example.com");
        loginRequest.setPassword("password123");

        testUser = User.builder()
            .id("test-uid-123")
            .username("test@example.com")
            .password("encoded-password")
            .email("test@example.com")
            .nickname("TestUser")
            .grade("Grade 10")
            .status(UserStatus.ACTIVE)
            .enabled(true)
            .provider(AuthProvider.LOCAL)
            .build();
    }

    @Test
    @DisplayName("用户注册成功")
    void register_Success() {
        // Given
        when(userRepository.existsByUsername(registerRequest.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(roleRepository.findByName("STUDENT")).thenReturn(Optional.of(new Role()));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("encoded-password");
        when(tokenProvider.generateAccessToken(any(User.class))).thenReturn("access-token");
        when(tokenProvider.generateRefreshToken(any(User.class))).thenReturn("refresh-token");

        // When
        AuthResponse response = authService.register(registerRequest);

        // Then
        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        assertNotNull(response.getUser());
        assertEquals("TestUser", response.getUser().getNickname());
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("用户注册 - 用户名已存在")
    void register_UsernameAlreadyExists() {
        // Given
        when(userRepository.existsByUsername(registerRequest.getUsername())).thenReturn(true);

        // When & Then
        assertThrows(BusinessException.class, () -> authService.register(registerRequest));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("用户注册 - 邮箱已存在")
    void register_EmailAlreadyExists() {
        // Given
        when(userRepository.existsByUsername(registerRequest.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(true);

        // When & Then
        assertThrows(BusinessException.class, () -> authService.register(registerRequest));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("用户登录成功")
    void login_Success() {
        // Given
        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUser);
        when(tokenProvider.generateAccessToken(testUser)).thenReturn("access-token");
        when(tokenProvider.generateRefreshToken(testUser)).thenReturn("refresh-token");

        // When
        AuthResponse response = authService.login(loginRequest);

        // Then
        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }
}
