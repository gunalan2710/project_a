package com.typebot.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.typebot.model.User;

import lombok.extern.slf4j.Slf4j;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * FIXED JWT Token Provider
 * Properly handles 512-bit key for HS512 algorithm
 * 
 * Security Note:
 * - HS512 requires key size >= 512 bits (64 characters)
 * - Using io.jsonwebtoken.security.Keys for secure key generation
 * - Never use short secrets like "my-secret"
 */
@Slf4j
@Component
public class JwtTokenProvider {

    /**
     * Secret key for signing tokens
     * MUST be at least 512 bits (64 characters) for HS512
     * 
     * Use this minimum 64-character key:
     * MyVeryLongSecretKeyThatIsAtLeast64CharactersLongForHS512Algorithm
     */
    @Value("${jwt.secret}")
    private String jwtSecretString;

    /**
     * Token expiration time in milliseconds
     * Default: 24 hours = 86400000 ms
     */
    @Value("${jwt.expiration:86400000}")
    private Long jwtExpirationMs;

    /**
     * Secure key generated from secret string
     * Initialized on first use
     */
    private SecretKey secretKey;

    /**
     * Get or create secure key
     * 
     * @return SecretKey for signing
     */
    private SecretKey getSecretKey() {
        if (secretKey == null) {
            // OPTION 1: Use provided secret (must be >= 512 bits / 64 chars)
            if (jwtSecretString != null && jwtSecretString.length() >= 64) {
                secretKey = Keys.hmacShaKeyFor(jwtSecretString.getBytes());
                log.info("Using provided JWT secret key");
            } else {
                // OPTION 2: Generate secure key if secret is too short
                log.warn("JWT secret is too short or not provided. Generating secure key.");
                secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS512);
            }
        }
        System.out.println(secretKey+"    key");
        return secretKey;
    }

    /**
     * Generate JWT token for user
     * 
     * @param user User entity
     * @return JWT token string
     * @throws Exception 
     */
    public String generateToken(User user) throws Exception {
        log.debug("Generating JWT token for user: {}", user.getEmail());

        try {
            Date now = new Date();
            Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

            String token = Jwts.builder()
                .setSubject(user.getEmail())
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .claim("userId", user.getId())
                .claim("email", user.getEmail())
                .claim("name", user.getName())
                .claim("role", user.getRole())
                // Use signWith with SecretKey instead of String
                .signWith(getSecretKey(), SignatureAlgorithm.HS512)
                .compact();

            log.info("JWT token generated successfully for: {}", user.getEmail());
            return token;

        } catch (Exception e) {
            log.error("Error generating JWT token", e);
            throw new Exception("Failed to generate JWT token", e);
        }
    }

    /**
     * Validate JWT token
     * 
     * @param token JWT token to validate
     * @return true if valid, false if invalid/expired
     */
//    public Boolean validateToken(String token) {
//        try {
//            log.debug("Validating JWT token");
//
//            // Use getSecretKey() with SecretKey type
//            Jwts.parserBuilder()
//                .setSigningKey(getSecretKey())
//                .build()
//                .parseClaimsJws(token);
//
//            log.info("JWT token is valid");
//            return true;
//
//        } catch (MalformedJwtException e) {
//            log.error("Invalid JWT token: {}", e.getMessage());
//            return false;
//        } catch (ExpiredJwtException e) {
//            log.error("Expired JWT token: {}", e.getMessage());
//            return false;
//        } catch (UnsupportedJwtException e) {
//            log.error("Unsupported JWT token: {}", e.getMessage());
//            return false;
//        } catch (IllegalArgumentException e) {
//            log.error("JWT claims string is empty: {}", e.getMessage());
//            return false;
//        } catch (SignatureException e) {
//            log.error("JWT signature validation failed: {}", e.getMessage());
//            return false;
//        }
//    }
    
    public Boolean validateToken(String token) {
        try {
            // Clean up possible "Bearer " prefix
//            if (token.startsWith("Bearer ")) {
//                token = token.substring(7);
//            }

            Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token);

            return true;

        } catch (JwtException | IllegalArgumentException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }


    /**
     * Get email from JWT token
     * 
     * @param token JWT token
     * @return Email address from token
     * @throws Exception 
     */
    public String getEmailFromToken(String token) throws Exception {
        try {
            log.debug("Extracting email from JWT token");

            Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

            String email = claims.getSubject();
            log.debug("Email extracted from token: {}", email);
            return email;

        } catch (Exception e) {
            log.error("Error extracting email from token: {}", e.getMessage());
            throw new Exception("Failed to extract email from token", e);
        }
    }

    /**
     * Get user ID from JWT token
     * 
     * @param token JWT token
     * @return User ID
     * @throws Exception 
     */
    public Long getUserIdFromToken(String token) throws Exception {
        try {
            log.debug("Extracting user ID from JWT token");

            Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

            Long userId = claims.get("userId", Long.class);
            log.debug("User ID extracted: {}", userId);
            return userId;

        } catch (Exception e) {
            log.error("Error extracting user ID: {}", e.getMessage());
            throw new Exception("Failed to extract user ID from token", e);
        }
    }

    /**
     * Get expiration date from JWT token
     * 
     * @param token JWT token
     * @return Expiration date
     * @throws Exception 
     */
    public Date getExpirationDateFromToken(String token) throws Exception {
        try {
            log.debug("Extracting expiration date from JWT token");

            Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

            Date expirationDate = claims.getExpiration();
            log.debug("Expiration date extracted: {}", expirationDate);
            return expirationDate;

        } catch (Exception e) {
            log.error("Error extracting expiration date: {}", e.getMessage());
            throw new Exception("Failed to extract expiration date", e);
        }
    }

    /**
     * Check if token is expired
     * 
     * @param token JWT token
     * @return true if expired, false if valid
     */
    public Boolean isTokenExpired(String token) {
        try {
            Date expirationDate = getExpirationDateFromToken(token);
            return expirationDate.before(new Date());
        } catch (Exception e) {
            log.error("Error checking token expiration: {}", e.getMessage());
            return true;
        }
    }

    /**
     * Get claims from JWT token
     * 
     * @param token JWT token
     * @return Claims object containing all token data
     * @throws Exception 
     */
    public Claims getClaimsFromToken(String token) throws Exception {
        try {
            log.debug("Extracting claims from JWT token");

            Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

            return claims;

        } catch (Exception e) {
            log.error("Error extracting claims: {}", e.getMessage());
            throw new Exception("Failed to extract claims from token", e);
        }
    }

    /**
     * Refresh JWT token
     * 
     * @param token Old JWT token
     * @return New JWT token
     * @throws Exception 
     */
    public String refreshToken(String token) throws Exception {
        try {
            log.debug("Refreshing JWT token");

            Claims claims = getClaimsFromToken(token);
            claims.setIssuedAt(new Date());

            Date expiryDate = new Date(System.currentTimeMillis() + jwtExpirationMs);
            claims.setExpiration(expiryDate);

            String newToken = Jwts.builder()
                .setClaims(claims)
                .signWith(getSecretKey(), SignatureAlgorithm.HS512)
                .compact();

            log.info("JWT token refreshed successfully");
            return newToken;

        } catch (Exception e) {
            log.error("Error refreshing token: {}", e.getMessage());
            throw new Exception("Failed to refresh token", e);
        }
    }
}