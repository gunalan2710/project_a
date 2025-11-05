package com.typebot.controller;

import com.typebot.ApiResponse.ApiResponse;
import com.typebot.ApiResponse.ApiResponseTemplete;
import com.typebot.dto.*;
import com.typebot.service.AuthenticationService;

import java.security.Principal;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

/**
 * Authentication Controller
 * Handles user authentication, registration, login, logout
 * 
 * Endpoints:
 * - POST   /api/v1/auth/register   - Register new user
 * - POST   /api/v1/auth/login      - Login user
 * - POST   /api/v1/auth/logout     - Logout user
 * - POST   /api/v1/auth/refresh    - Refresh JWT token
 * - GET    /api/v1/auth/verify     - Verify token
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "*")
public class AuthenticationController {

    @Autowired
    @Lazy
    private AuthenticationService authenticationService;
    
    @Autowired
    ApiResponseTemplete apires;

    /**
     * Register new user
     * 
     * POST /api/v1/auth/register
     * 
     * @param request Registration request with email, password, name
     * @return LoginResponse with JWT token and user details
     * 
     * Example Request:
     * {
     *   "email": "user@example.com",
     *   "password": "password123",
     *   "name": "John Doe"
     * }
     * 
     * Example Response:
     * {
     *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
     *   "email": "user@example.com",
     *   "name": "John Doe",
     *   "expiresAt": "2024-01-15T10:30:00Z"
     * }
     * @throws Exception 
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(
            @Valid @RequestBody RegisterRequest request) throws Exception {
    	
    	try {
    		 log.info("User registration attempt for email: {}", request.getEmail());
    	        
    	        // Call service to handle registration
    	        LoginResponse response = authenticationService.register(request);
    	        
    	        log.info("User registered successfully: {}", request.getEmail());
    	        
    	        return apires.apires(response, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 400, false, e.getMessage());
		}
        
       
    }

    /**
     * User login
     * 
     * POST /api/v1/auth/login
     * 
     * @param request Login request with email and password
     * @return LoginResponse with JWT token
     * 
     * Example Request:
     * {
     *   "email": "user@example.com",
     *   "password": "password123"
     * }
     * 
     * Example Response:
     * {
     *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
     *   "email": "user@example.com",
     *   "name": "John Doe",
     *   "expiresAt": "2024-01-15T10:30:00Z"
     * }
     * @throws Exception 
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(
            @Valid @RequestBody LoginRequest request) throws Exception {
    	try {
    		log.info("Login attempt for email: {}", request.getEmail());
            
            // Authenticate user
            LoginResponse response = authenticationService.login(request);
            
            log.info("User logged in successfully: {}", request.getEmail());
            
            return apires.apires(response, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false, e.getMessage());
		}
    }

    /**
     * Refresh JWT token
     * 
     * POST /api/v1/auth/refresh
     * 
     * @param refreshToken Old token to refresh
     * @return LoginResponse with new JWT token
     * 
     * Example Request:
     * {
     *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
     * }
     * 
     * Example Response:
     * {
     *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
     *   "email": "user@example.com",
     *   "name": "John Doe",
     *   "expiresAt": "2024-01-15T10:30:00Z"
     * }
     * @throws Exception 
     */
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refreshToken(
            @RequestBody RefreshTokenRequest refreshToken) throws Exception {
        
        log.info("Token refresh request");
        
        // Refresh the token
        LoginResponse response = authenticationService.refreshToken(
            refreshToken.getToken()
        );
        
        log.info("Token refreshed successfully");
        
        return ResponseEntity.ok(response);
    }

    /**
     * Verify JWT token
     * 
     * GET /api/v1/auth/verify?token=...
     * 
     * @param token JWT token to verify
     * @return TokenVerificationResponse with validity status
     * 
     * Example Response:
     * {
     *   "valid": true,
     *   "email": "user@example.com",
     *   "expiresAt": "2024-01-15T10:30:00Z"
     * }
     */
    @GetMapping("/verify")
    public ResponseEntity<TokenVerificationResponse> verifyToken(
            @RequestParam String token) {
        
        log.info("Token verification request");
        
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        // Verify token
        TokenVerificationResponse response = authenticationService
            .verifyToken(token);
        
        return ResponseEntity.ok(response);
    }
    
//    @GetMapping("/verify")
//    public ResponseEntity<TokenVerificationResponse> verifyToken(
//            @RequestHeader("Authorization") String authorizationHeader) {
//
//        log.info("Token verification request");
//
//        // Remove "Bearer " prefix if present
//        String token = authorizationHeader.startsWith("Bearer ") 
//                ? authorizationHeader.substring(7) 
//                : authorizationHeader;
//
//        TokenVerificationResponse response = authenticationService.verifyToken(token);
//        return ResponseEntity.ok(response);
//    }


    /**
     * Logout user
     * 
     * POST /api/v1/auth/logout
     * Authorization: Bearer {token}
     * 
     * @return Success response
     * 
     * Example Response:
     * {
     *   "success": true,
     *   "message": "Logged out successfully"
     * }
     */
    @PostMapping("/logout")
    public ResponseEntity<AuthResponse> logout() {
        
        log.info("Logout request");
        
        // Perform logout
        authenticationService.logout();
        
        AuthResponse response = AuthResponse.builder()
            .success(true)
            .message("Logged out successfully")
            .build();
        
        log.info("User logged out successfully");
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get current user details
     * 
     * GET /api/v1/auth/me
     * Authorization: Bearer {token}
     * 
     * @return Current user details
     * 
     * Example Response:
     * {
     *   "id": 1,
     *   "email": "user@example.com",
     *   "name": "John Doe"
     * }
     * @throws Exception 
     */
    @GetMapping("/me")
    public ResponseEntity<UserDTO> getCurrentUser() throws Exception {
        
        log.info("Get current user request");
        
        // Get current user
        UserDTO user = authenticationService.getCurrentUser();
        
        return ResponseEntity.ok(user);
    }

    /**
     * Validate email
     * 
     * POST /api/v1/auth/validate-email
     * 
     * @param request Email validation request
     * @return Validation response
     * 
     * Example Request:
     * {
     *   "email": "user@example.com"
     * }
     * 
     * Example Response:
     * {
     *   "available": true,
     *   "message": "Email is available"
     * }
     */
//    @PostMapping("/validate-email")
//    public ResponseEntity<EmailValidationResponse> validateEmail(
//            @RequestBody EmailValidationRequest request) {
//        
//        log.info("Email validation request for: {}", request.getEmail());
//        
//        // Check if email is available
//        EmailValidationResponse response = authenticationService
//            .validateEmail(request.getEmail());
//        
//        return ResponseEntity.ok(response);
//    }

    /**
     * Change password
     * 
     * POST /api/v1/auth/change-password
     * Authorization: Bearer {token}
     * 
     * @param request Old password and new password
     * @return Success response
     * 
     * Example Request:
     * {
     *   "oldPassword": "oldPassword123",
     *   "newPassword": "newPassword456"
     * }
     * 
     * Example Response:
     * {
     *   "success": true,
     *   "message": "Password changed successfully"
     * }
     * @throws Exception 
     */
    @PostMapping("/change-password")
    public ResponseEntity<AuthResponse> changePassword(
            @Valid @RequestBody ChangePasswordRequest request) throws Exception {
        
        log.info("Change password request");
        
        // Change password
        authenticationService.changePassword(request);
        
        AuthResponse response = AuthResponse.builder()
            .success(true)
            .message("Password changed successfully")
            .build();
        
        log.info("Password changed successfully");
        
        return ResponseEntity.ok(response);
    }

    /**
     * Request password reset
     * 
     * POST /api/v1/auth/forgot-password
     * 
     * @param request Email address
     * @return Success response
     * 
     * Example Request:
     * {
     *   "email": "user@example.com"
     * }
     * 
     * Example Response:
     * {
     *   "success": true,
     *   "message": "Reset link sent to email"
     * }
     * @throws Exception 
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<AuthResponse> forgotPassword(
            @RequestBody ForgotPasswordRequest request) throws Exception {
        
        log.info("Forgot password request for email: {}", request.getEmail());
        
        // Send reset email
        authenticationService.sendPasswordResetEmail(request.getEmail());
        
        AuthResponse response = AuthResponse.builder()
            .success(true)
            .message("Reset link sent to email")
            .build();
        
        log.info("Password reset email sent to: {}", request.getEmail());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Reset password with token
     * 
     * POST /api/v1/auth/reset-password
     * 
     * @param request Reset token and new password
     * @return Success response
     * 
     * Example Request:
     * {
     *   "token": "reset_token_here",
     *   "newPassword": "newPassword456"
     * }
     * 
     * Example Response:
     * {
     *   "success": true,
     *   "message": "Password reset successfully"
     * }
     * @throws Exception 
     */
    @PostMapping("/reset-password")
    public ResponseEntity<AuthResponse> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) throws Exception {
        
        log.info("Password reset request");
        
        // Reset password
        authenticationService.resetPassword(request);
        
        AuthResponse response = AuthResponse.builder()
            .success(true)
            .message("Password reset successfully")
            .build();
        
        log.info("Password reset successfully");
        
        return ResponseEntity.ok(response);
    }

    /**
     * Update user profile
     * 
     * PUT /api/v1/auth/me
     * Authorization: Bearer {token}
     * 
     * @param request Updated user information
     * @return Updated user DTO
     * 
     * Example Request:
     * {
     *   "name": "Jane Doe",
     *   "email": "jane@example.com"
     * }
     * 
     * Example Response:
     * {
     *   "id": 1,
     *   "email": "jane@example.com",
     *   "name": "Jane Doe"
     * }
     * @throws Exception 
     */
    @PutMapping("/me")
    public ResponseEntity<UserDTO> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request) throws Exception {
        
        log.info("Update profile request");
        
        // Update user profile
        UserDTO updatedUser = authenticationService.updateProfile(request);
        
        log.info("Profile updated successfully");
        
        return ResponseEntity.ok(updatedUser);
    }
   
}