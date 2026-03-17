package com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_service;


import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto.AuthResponse;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto.ChangePasswordRequest;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto.LoginRequest;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto.RefreshTokenRequest;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto.RegisterRequest;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_dto.UserResponse;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_enity.RefreshToken;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_enity.Role;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_enity.User;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_repository.RefreshTokenRepository;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_repository.ResourceNotFoundException;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_repository.RoleRepository;
import com.lms.loan_management_system.loan_management_system_auth.loan_management_system_auth_repository.UserRepository;
import com.lms.loan_management_system.loan_management_system_common_exception.BadRequestException;
import com.lms.loan_management_system.loan_management_system_common_exception.ResourceAlreadyExistsException;
import com.lms.loan_management_system.loan_management_system_common_exception.UnauthorizedException;
import com.lms.loan_management_system.loan_management_system_config.loan_management_system_config_security.JwtService;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Set;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private static final String DEFAULT_CUSTOMER_ROLE = "ROLE_CUSTOMER";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public AuthServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
 
    }

    // ─── Register ────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException(
                    "An account with email '" + request.getEmail() + "' already exists");
        }

        Role customerRole = roleRepository.findByName(DEFAULT_CUSTOMER_ROLE)
                .orElseThrow(() -> new ResourceNotFoundException("Role", DEFAULT_CUSTOMER_ROLE));

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .enabled(true)
                .accountLocked(false)
                .roles(Set.of(customerRole))
                .build();

        User savedUser = userRepository.save(user);
        log.info("New user registered: {} (id={})", savedUser.getEmail(), savedUser.getId());

        return buildAuthResponse(savedUser);
    }

    // ─── Login ───────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (BadCredentialsException ex) {
            // Handled by Spring Security + GlobalExceptionHandler
            throw ex;
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getEmail()));

        // Revoke old refresh tokens and update last login
        refreshTokenRepository.revokeAllUserTokens(user);
        userRepository.updateLastLogin(user.getId(), LocalDateTime.now());
        user.resetFailedLoginAttempts();

        log.info("User logged in: {} (id={})", user.getEmail(), user.getId());

        return buildAuthResponse(user);
    }

    // ─── Refresh Token ───────────────────────────────────────────────────────

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (!refreshToken.isValid()) {
            throw new UnauthorizedException("Refresh token has expired or been revoked. Please log in again.");
        }

        User user = refreshToken.getUser();

        // Rotate refresh token for security
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        return buildAuthResponse(user);
    }

    // ─── Logout ──────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void logout(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        log.info("User logged out: {}", refreshToken.getUser().getEmail());
    }

    // ─── Change Password ─────────────────────────────────────────────────────

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("New password and confirmation do not match");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", String.valueOf(userId)));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new BadRequestException("New password must be different from current password");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Invalidate all sessions after password change
        refreshTokenRepository.revokeAllUserTokens(user);

        log.info("Password changed for user id={}", userId);
    }

    // ─── Get Current User ────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
        return toResponse(user);
    }

    // ─── Private Helpers ─────────────────────────────────────────────────────

    private AuthResponse buildAuthResponse(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        String rawRefreshToken = jwtService.generateRefreshToken(user);

        // Persist refresh token
        RefreshToken refreshToken = RefreshToken.builder()
                .token(rawRefreshToken)
                .user(user)
                .expiryDate(LocalDateTime.now().plusSeconds(
                        jwtService.getExpirationSeconds() * 7))  // 7x access token life
                .build();
        refreshTokenRepository.save(refreshToken);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(rawRefreshToken)
                .expiresIn(jwtService.getExpirationSeconds())
                .user(toResponse(user))
                .build();
    }

	private UserResponse toResponse(User user) {
		// TODO Auto-generated method stub
		
		UserResponse ur = new UserResponse();
		ur.setEmail(user.getEmail());
		ur.setFirstName(user.getFirstName());
		ur.setFullName(user.getFullName());
		ur.setId(user.getId());
		ur.setRoles(user.getRoles());
		ur.setLastName(user.getLastName());
		ur.setLastLoginAt(user.getLastLoginAt());
		ur.setCreatedAt(user.getCreatedAt());
		ur.setPhoneNumber(user.getPhoneNumber());
		ur.setEnabled(user.isEnabled());
		return ur;
	}
}

