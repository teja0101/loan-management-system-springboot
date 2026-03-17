package com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto;


import lombok.*;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Set;

import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_enity.Role;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String phoneNumber;
    private boolean enabled;
    private Set<Role> roles;
    private LocalDateTime lastLoginAt;
    private  LocalDateTime createdAt;
}