package com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_service;

import org.springframework.stereotype.Service;

import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto.AuthResponse;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto.ChangePasswordRequest;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto.LoginRequest;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto.RefreshTokenRequest;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto.RegisterRequest;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto.UserResponse;



@Service
public interface AuthService {


    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    void logout(String refreshToken);

    void changePassword(Long userId, ChangePasswordRequest request);

    UserResponse getCurrentUser(String email);
}
