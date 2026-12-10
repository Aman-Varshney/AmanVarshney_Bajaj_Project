package com.mms.userservice.dto;

import java.time.LocalDateTime;

import com.mms.userservice.enums.UserRole;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserResponse {

    private Long id;

    private String firstName;

    private String lastName;

    private String email;

    private UserRole role;

    private LocalDateTime createdAt;
}

