package com.intellitask.infrastructure.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private String id;

    private String username;

    private String email;

    private String nickname;

    private String avatar;

    private String grade;

    private String status;

    private Set<String> roles;

    private Set<String> permissions;

    private LocalDateTime createdAt;

    public static UserDTO fromEntity(com.intellitask.domain.model.User user) {
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .grade(user.getGrade())
                .status(user.getStatus().name())
                .roles(user.getUserRoles().stream()
                        .map(userRole -> userRole.getRole().getName())
                        .collect(Collectors.toSet()))
                .permissions(user.getUserRoles().stream()
                        .flatMap(userRole -> userRole.getRole().getRolePermissions().stream())
                        .map(rolePermission -> rolePermission.getPermission().getName())
                        .collect(Collectors.toSet()))
                .createdAt(user.getCreatedAt())
                .build();
    }
}
