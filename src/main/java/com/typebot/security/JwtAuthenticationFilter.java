package com.typebot.security;

import java.io.IOException;
import java.security.SignatureException;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.typebot.ApiResponse.ApiResponse;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
	
 private static final ObjectMapper objectMapper = new ObjectMapper();

    private final CustomUserDetailsService userDetailsService;
    private final JwtUtils jwtUtils;

    public JwtAuthenticationFilter(CustomUserDetailsService userDetailsService, JwtUtils jwtUtils) {
        this.userDetailsService = userDetailsService;
        this.jwtUtils = jwtUtils;
    }


    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // Skip JWT validation for public endpoints
        if (path.contains("/register") || path.contains("/login")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = getTokenFromRequest(request);

//            if (token == null ) {
//                // ✅ Template method use பண்ணுங்க
//                sendErrorResponse(response, 401, "Authorization token is missing");
//                return;
//            }

            if (token!=null && !jwtTokenProvider.validateToken(token)) {
                sendErrorResponse(response, 401, "Invalid or expired token");
                return;
            }
            
            if(token!=null) {
            String email = jwtTokenProvider.getEmailFromToken(token);

            UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(
                    email, null, Collections.emptyList()
                );

            SecurityContextHolder.getContext().setAuthentication(auth);
            System.out.println(email + " - User authenticated via JWT");
            }

            filterChain.doFilter(request, response);

        } catch (ExpiredJwtException e) {
            sendErrorResponse(response, 401, "Token has expired");
            
        } catch (MalformedJwtException e) {
            sendErrorResponse(response, 400, "Malformed token");
            
        } catch (SignatureException e) {
            sendErrorResponse(response, 401, "Invalid token signature");
            
        } catch (Exception e) {
            System.err.println("Authentication error: " + e.getMessage());
            e.printStackTrace();
            sendErrorResponse(response, 500, "Authentication failed");
        }
    }
//    
//    @Override
//    protected void doFilterInternal(HttpServletRequest request, 
//            HttpServletResponse response, FilterChain filterChain) 
//            throws ServletException, IOException {
//        
//        String path = request.getRequestURI();
//        
//        // Skip JWT validation for public endpoints
//        if (path.contains("/register")) {
//            filterChain.doFilter(request, response);
//            return;
//        }
//        
//        try {
//            String token = getTokenFromRequest(request);
//            System.out.println(token);
//            
//            if (token != null && jwtTokenProvider.validateToken(token)) {
//                String email = jwtTokenProvider.getEmailFromToken(token);
//                
//                // Create and set authentication in context
//                UsernamePasswordAuthenticationToken auth = 
//                    new UsernamePasswordAuthenticationToken(
//                        email, null, Collections.emptyList()
//                    );
//                
//                SecurityContextHolder.getContext().setAuthentication(auth);
//                System.out.println(email + " - User authenticated via JWT");
//            }
//        } catch (Exception e) {
//            System.err.println("Cannot set user authentication: " + e.getMessage());
//        }
//        
//        filterChain.doFilter(request, response);
//    }
    
    private String getTokenFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            System.out.println("Authorization header found, token extracted");
            return token;
        }
        return null;
    }
    
    
    public static void sendErrorResponse(HttpServletResponse response,
			int status,
			String message) throws IOException {
		ApiResponse apiResponse = new ApiResponse();
		apiResponse.setSuccess(false);
		apiResponse.setStatus(status);
		apiResponse.setMessage(message);
		apiResponse.setData(null);

		response.setStatus(status);
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");

		String jsonResponse = objectMapper.writeValueAsString(apiResponse);
		response.getWriter().write(jsonResponse);
}
}
