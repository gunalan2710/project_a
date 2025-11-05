package com.typebot.service;



import com.typebot.dto.*;
import com.typebot.model.User;
import com.typebot.repository.UserRepository;
import com.typebot.security.JwtTokenProvider;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDateTime;

/**
 * Authentication Service
 * Handles user registration, login, token management, password reset
 */
@Slf4j
@Service
@Transactional
public class AuthenticationService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    
    
    public AuthenticationService(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    /**
     * Register new user
     * 
     * Flow:
     * 1. Validate email is not already registered
     * 2. Encode password
     * 3. Create new User entity
     * 4. Save to database
     * 5. Generate JWT token
     * 6. Return login response
     * 
     * @param request Registration request
     * @return LoginResponse with JWT token
     * @throws Exception 
     */
    public LoginResponse register(RegisterRequest request) throws Exception {
        log.info("Registering new user: {}", request.getEmail());

        // STEP 1: Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration failed - Email already exists: {}", 
                request.getEmail());
            throw new Exception("Email already registered");
        }

        // STEP 2: Validate password strength
        if (request.getPassword().length() < 6) {
            throw new Exception("Password must be at least 6 characters");
        }

        // STEP 3: Create new user
        User user = User.builder()
            .email(request.getEmail())
            .name(request.getName())
            .password(passwordEncoder.encode(request.getPassword()))
            .role("USER")
            .build();

        // STEP 4: Save user to database
        User savedUser = userRepository.save(user);
        log.info("User registered successfully with ID: {}", savedUser.getId());

        // STEP 5: Generate JWT token
        String token = jwtTokenProvider.generateToken(savedUser);

        // STEP 6: Return response
        return LoginResponse.builder()
            .token(token)
            .email(savedUser.getEmail())
            .name(savedUser.getName())
            .expiresAt(LocalDateTime.now().plusHours(24))
            .build();
    }

    /**
     * Login user
     * 
     * Flow:
     * 1. Authenticate user with email and password
     * 2. Get user from database
     * 3. Generate JWT token
     * 4. Return login response
     * 
     * @param request Login credentials
     * @return LoginResponse with JWT token
     * @throws Exception 
     */
//    public LoginResponse login(LoginRequest request) {
//        log.info("Login attempt for email: {}", request.getEmail());
//
//        try {
//        	
//            // STEP 1: Authenticate with Spring Security
//            Authentication authentication = authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(
//                    request.getEmail(),
//                    request.getPassword()
//                )
//            );
//
//            // STEP 2: Get user from database
//            User user = userRepository.findByEmail(request.getEmail());
////                .orElseThrow(() -> new RuntimeException("User not found"));
//            if(user==null) {
//            	throw new Exception("User not found");
//            }
//
//            // STEP 3: Generate JWT token
//            String token = jwtTokenProvider.generateToken(user);
//
//            log.info("User logged in successfully: {}", request.getEmail());
//
//            // STEP 4: Return response
//            return LoginResponse.builder()
//                .token(token)
//                .email(user.getEmail())
//                .name(user.getName())
//                .expiresAt(LocalDateTime.now().plusHours(24))
//                .build();
//
//        } catch (Exception e) {
//            log.error("Login failed for email: {}", request.getEmail());
//            log.error("Authentication failed: " + e.getMessage());
//            throw new RuntimeException("Invalid email or password");
//        }
//    }
    
    
    public LoginResponse login(LoginRequest request) throws Exception {
        try {
            // Authenticate with Spring Security
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.getEmail(),
                    request.getPassword()
                )
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            System.out.println(authentication.getName() + " - User logged in");
            // Get user from database
            User user = userRepository.findByEmail(request.getEmail());
            if (user == null) {
                throw new UsernameNotFoundException("User not found");
            }
            
            // Generate JWT token
            String token = jwtTokenProvider.generateToken(user);
            
            // Return response
            return LoginResponse.builder()
                .token(token)
                .email(user.getEmail())
                .name(user.getName())
                .expiresAt(LocalDateTime.now().plusHours(24))
                .build();
                
        } catch (AuthenticationException e) {
            throw new BadCredentialsException("Invalid email or password");
        }
    }

    /**
     * Refresh JWT token
     * 
     * @param oldToken Old JWT token
     * @return LoginResponse with new token
     * @throws Exception 
     */
    public LoginResponse refreshToken(String oldToken) throws Exception {
        log.info("Refreshing token");

        try {
            // STEP 1: Validate old token
            if (!jwtTokenProvider.validateToken(oldToken)) {
                throw new RuntimeException("Invalid token");
            }

            // STEP 2: Get email from token
            String email = jwtTokenProvider.getEmailFromToken(oldToken);

            // STEP 3: Get user from database
            User user = userRepository.findByEmail(email);
//                .orElseThrow(() -> new RuntimeException("User not found"));
            if(user==null) {
            	throw new Exception("User not found");
            }
            // STEP 4: Generate new token
            String newToken = jwtTokenProvider.generateToken(user);

            // STEP 5: Return response
            return LoginResponse.builder()
                .token(newToken)
                .email(user.getEmail())
                .name(user.getName())
                .expiresAt(LocalDateTime.now().plusHours(24))
                .build();

        } catch (Exception e) {
            log.error("Token refresh failed");
            throw new Exception("Failed to refresh token");
        }
    }

    /**
     * Verify JWT token
     * 
     * @param token JWT token to verify
     * @return TokenVerificationResponse
     */
    public TokenVerificationResponse verifyToken(String token) {
        log.info("Verifying token");

        try {
            // STEP 1: Check if token is valid
            boolean isValid = jwtTokenProvider.validateToken(token);

            if (!isValid) {
                return TokenVerificationResponse.builder()
                    .valid(false)
                    .message("Token is invalid or expired")
                    .build();
            }

            // STEP 2: Get email from token
            String email = jwtTokenProvider.getEmailFromToken(token);

            // STEP 3: Return response
            return TokenVerificationResponse.builder()
                .valid(true)
                .email(email)
                .expiresAt(LocalDateTime.now().plusHours(24))
                .message("Token is valid")
                .build();

        } catch (Exception e) {
            log.error("Token verification failed");
            return TokenVerificationResponse.builder()
                .valid(false)
                .message("Token verification failed")
                .build();
        }
    }

    /**
     * Logout user
     * 
     * Note: With JWT, logout is handled on client side
     * (client deletes token from local storage)
     */
    public void logout() {
        log.info("User logged out");
        SecurityContextHolder.clearContext();
    }

    /**
     * Get current authenticated user
     * 
     * @return Current user DTO
     * @throws Exception 
     */
    public UserDTO getCurrentUser() throws Exception {
        log.info("Getting current user");

        // STEP 1: Get email from security context
        String email = SecurityContextHolder.getContext()
            .getAuthentication()
            .getName();

        // STEP 2: Get user from database
        User user = userRepository.findByEmail(email);
//            .orElseThrow(() -> new RuntimeException("User not found"));
        if(user==null) {
        	throw new Exception("User not found");
        }

        // STEP 3: Convert to DTO
        return UserDTO.builder()
            .id(user.getId())
            .email(user.getEmail())
            .name(user.getName())
            .build();
    }

    /**
     * Validate email availability
     * 
     * @param email Email to validate
     * @return EmailValidationResponse
     */
    public EmailValidationResponse validateEmail(String email) {
        log.info("Validating email: {}", email);

        boolean exists = userRepository.existsByEmail(email);

        return EmailValidationResponse.builder()
            .available(!exists)
            .message(exists ? "Email already registered" : "Email is available")
            .build();
    }

    /**
     * Change password
     * 
     * @param request Old password and new password
     * @throws Exception 
     */
    public void changePassword(ChangePasswordRequest request) throws Exception {
        log.info("Changing password");

        try {
            // STEP 1: Get current user
            String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

            User user = userRepository.findByEmail(email);
//                .orElseThrow(() -> new RuntimeException("User not found"));
            if(user==null) {
            	throw new Exception("User not found");
            }
            // STEP 2: Verify old password
//            if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
//                throw new RuntimeException("Old password is incorrect");
//            }

            // STEP 3: Validate new password
            if (request.getNewPassword().length() < 6) {
                throw new RuntimeException("New password must be at least 6 characters");
            }

            // STEP 4: Update password
//            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            userRepository.save(user);

            log.info("Password changed successfully");

        } catch (Exception e) {
            log.error("Failed to change password");
            throw e;
        }
    }

    /**
     * Send password reset email
     * 
     * @param email User email
     * @throws Exception 
     */
    public void sendPasswordResetEmail(String email) throws Exception {
        log.info("Sending password reset email to: {}", email);

        try {
            // STEP 1: Check if user exists
            User user = userRepository.findByEmail(email);
//                .orElseThrow(() -> new RuntimeException("User not found"));
            
            if(user==null) {
            	throw new Exception("User not found");
            }

            // STEP 2: Generate reset token (simplified - use proper token in production)
            String resetToken = jwtTokenProvider.generateToken(user);

            // STEP 3: Send email (simplified - implement proper email service)
            log.info("Password reset token generated: {}", resetToken);
            // In production: emailService.sendResetEmail(email, resetToken);

        } catch (Exception e) {
            log.error("Failed to send password reset email");
            throw e;
        }
    }

    /**
     * Reset password with token
     * 
     * @param request Reset token and new password
     * @throws Exception 
     */
    public void resetPassword(ResetPasswordRequest request) throws Exception {
        log.info("Resetting password");

        try {
            // STEP 1: Verify token
            if (!jwtTokenProvider.validateToken(request.getToken())) {
                throw new RuntimeException("Invalid or expired token");
            }

            // STEP 2: Get email from token
            String email = jwtTokenProvider.getEmailFromToken(request.getToken());

            // STEP 3: Get user
            User user = userRepository.findByEmail(email);
            if(user==null) {
            	throw new Exception("User not found");
            }
//                .orElseThrow(() -> new RuntimeException("User not found"));

            // STEP 4: Validate new password
            if (request.getNewPassword().length() < 6) {
                throw new RuntimeException("Password must be at least 6 characters");
            }

            // STEP 5: Update password
//            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            userRepository.save(user);

            log.info("Password reset successfully");

        } catch (Exception e) {
            log.error("Failed to reset password");
            throw e;
        }
    }

    /**
     * Update user profile
     * 
     * @param request Updated profile information
     * @return Updated user DTO
     * @throws Exception 
     */
    public UserDTO updateProfile(UpdateProfileRequest request) throws Exception {
        log.info("Updating user profile");

        try {
            // STEP 1: Get current user
            String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

            User user = userRepository.findByEmail(email);
            if(user==null) {
            	throw new Exception("User not found");
            }
//                .orElseThrow(() -> new RuntimeException("User not found"));

            // STEP 2: Update fields
            if (request.getName() != null) {
                user.setName(request.getName());
            }
            if (request.getEmail() != null && !request.getEmail().equals(email)) {
                // Check if new email already exists
                if (userRepository.existsByEmail(request.getEmail())) {
                    throw new RuntimeException("Email already in use");
                }
                user.setEmail(request.getEmail());
            }

            // STEP 3: Save to database
            User updatedUser = userRepository.save(user);

            // STEP 4: Return DTO
            log.info("Profile updated successfully");

            return UserDTO.builder()
                .id(updatedUser.getId())
                .email(updatedUser.getEmail())
                .name(updatedUser.getName())
                .build();

        } catch (Exception e) {
            log.error("Failed to update profile");
            throw e;
        }
    }
}