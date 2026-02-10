package com.intellitask.application.service.impl;

import com.intellitask.application.service.AuthService;
import com.intellitask.domain.model.Role;
import com.intellitask.domain.model.User;
import com.intellitask.domain.model.UserProfile;
import com.intellitask.domain.model.UserRole;
import com.intellitask.domain.model.UserRoleId;
import com.intellitask.domain.model.enums.AuthProvider;
import com.intellitask.domain.model.enums.UserStatus;
import com.intellitask.infrastructure.dto.auth.AuthResponse;
import com.intellitask.infrastructure.dto.auth.LoginRequest;
import com.intellitask.infrastructure.dto.auth.RefreshTokenRequest;
import com.intellitask.infrastructure.dto.auth.RegisterRequest;
import com.intellitask.infrastructure.dto.auth.UserDTO;
import com.intellitask.infrastructure.exception.BusinessException;
import com.intellitask.infrastructure.exception.ErrorCode;
import com.intellitask.infrastructure.repository.RoleRepository;
import com.intellitask.infrastructure.repository.UserProfileRepository;
import com.intellitask.infrastructure.repository.UserRepository;
import com.intellitask.infrastructure.repository.UserRoleRepository;
import com.intellitask.infrastructure.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final UserProfileRepository userProfileRepository;

    private final UserRoleRepository userRoleRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtTokenProvider tokenProvider;

    private final AuthenticationManager authenticationManager;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException(ErrorCode.USERNAME_ALREADY_EXISTS);
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        Role defaultRole = roleRepository.findByName("STUDENT")
                .orElseThrow(() -> new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "默认角色不存在"));

        User user = User.builder()
                .id(UUID.randomUUID().toString())
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .nickname(request.getNickname())
                .grade(request.getGrade())
                .status(UserStatus.ACTIVE)
                .enabled(true)
                .provider(AuthProvider.LOCAL)
                .build();

        userRepository.save(user);
        log.info("用户注册成功: {}", user.getUsername());

        UserRole userRole = UserRole.builder()
                .id(new UserRoleId(user.getId(), defaultRole.getId()))
                .user(user)
                .role(defaultRole)
                .build();
        userRoleRepository.save(userRole);

        // Create or update user profile for unified identity
        UserProfile profile = UserProfile.builder()
                .id(user.getId())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .grade(user.getGrade())
                .build();
        userProfileRepository.save(profile);

        String accessToken = tokenProvider.generateAccessToken(user);
        String refreshToken = tokenProvider.generateRefreshToken(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtExpiration)
                .user(UserDTO.fromEntity(user))
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        User user = (User) authentication.getPrincipal();

        String accessToken = tokenProvider.generateAccessToken(user);
        String refreshToken = tokenProvider.generateRefreshToken(user);

        log.info("用户登录成功: {}", user.getUsername());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtExpiration)
                .user(UserDTO.fromEntity(user))
                .build();
    }

    @Override
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        if (!tokenProvider.validateToken(refreshToken)) {
            throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
        }

        if (tokenProvider.isTokenExpired(refreshToken)) {
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED);
        }

        String username = tokenProvider.getUsernameFromToken(refreshToken);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        String accessToken = tokenProvider.generateAccessToken(user);
        String newRefreshToken = tokenProvider.generateRefreshToken(user);

        log.info("刷新令牌成功: {}", username);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtExpiration)
                .user(UserDTO.fromEntity(user))
                .build();
    }

    @Override
    @Transactional
    public void logout(String username) {
        log.info("用户登出: {}", username);
        SecurityContextHolder.clearContext();
    }
}
