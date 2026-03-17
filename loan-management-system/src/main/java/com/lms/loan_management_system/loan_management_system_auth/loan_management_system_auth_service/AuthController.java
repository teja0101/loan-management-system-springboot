package com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_service;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto.AuthResponse;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto.ChangePasswordRequest;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto.LoginRequest;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto.RefreshTokenRequest;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto.RegisterRequest;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto.UserResponse;
import com.lms.loan_management_system.loan_management_system_common_exception.ApiResponse;

@Slf4j
@RestController
@RequestMapping()
public class AuthController {

    private final AuthServiceImpl authService;

    public AuthController(AuthServiceImpl authService) {
        this.authService = authService;
    }

    // cheking
    @GetMapping("/")
    public String Home (){
    	
    	
    	return "this test 100";
    }
    /**
     * POST /api/auth/register
     * Register a new customer account.
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse response = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Account created successfully", response));
    }
    
    
    
    

    /**
     * POST /api/auth/login
     * Authenticate and receive access + refresh tokens.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok("Login successful", response));
    }

    /**
     * POST /api/auth/refresh-token
     * Exchange a valid refresh token for new access + refresh tokens.
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {

        AuthResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.ok("Token refreshed successfully", response));
    }

    /**
     * POST /api/auth/logout
     * Revoke the provided refresh token.
     */
    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> logout(
            @Valid @RequestBody RefreshTokenRequest request) {

        authService.logout(request.getRefreshToken());
        return ResponseEntity.ok(ApiResponse.ok("Logged out successfully", null));
    }

    /**
     * GET /api/auth/me
     * Get the currently authenticated user's profile.
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(
            @AuthenticationPrincipal UserDetails userDetails) {

        UserResponse user = authService.getCurrentUser(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok(user));
    }

    /**
     * PUT /api/auth/change-password
     * Change password for the authenticated user.
     */
    @PutMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ChangePasswordRequest request) {

        // Extract user id from the authenticated principal (our User entity)
    	 com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_enity.User  user =
                (com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_enity.User) userDetails;

        authService.changePassword(user.getId(), request);
        return ResponseEntity.ok(ApiResponse.ok("Password changed successfully. Please log in again.", null));
    }
}
