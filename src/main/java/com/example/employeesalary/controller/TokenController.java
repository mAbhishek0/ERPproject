package com.example.employeesalary.controller;

import com.example.employeesalary.service.TokenService;
import jakarta.servlet.http.Cookie;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller for handling token operations like refresh.
 *
 * This endpoint supports the cookie-based Google OAuth flow. It reads the
 * refresh token from an HttpOnly cookie or (as fallback) from the server
 * session, exchanges it at Google for a new access token (and optionally a
 * new refresh token and id_token), updates cookies/session, and returns the
 * new access token payload to the caller.
 *
 * Frontend note: in cookie "session" mode, the client does not attach an
 * Authorization header and relies on the HttpOnly id_token cookie for auth.
 */
@RestController
@RequestMapping("/api/auth")
public class TokenController {

    private static final Logger logger = LoggerFactory.getLogger(TokenController.class);
    
    private final TokenService tokenService;
    
    public TokenController(TokenService tokenService) {
        this.tokenService = tokenService;
    }
    
    /**
     * Refresh access token using the Google OAuth refresh_token.
     *
     * Order of sources for refresh_token:
     * 1) HttpOnly cookie named "refresh_token"
     * 2) Request parameter "refresh_token" (fallback)
     * 3) Server session attribute "refresh_token" (fallback)
     *
     * On success:
     * - Updates session with new access_token (and refresh_token if returned)
     * - Refreshes cookies (refresh_token, and id_token if present)
     * - Returns access_token JSON and expires_in for client convenience
     */
    @PostMapping("/refresh")
    public ResponseEntity<Map<String, String>> refreshTokens(
            @CookieValue(value = "refresh_token", required = false) String refreshToken,
            HttpServletRequest request,
            HttpServletResponse response) {
        
        if (refreshToken == null) {
            // Try to get from request parameters as fallback
            refreshToken = request.getParameter("refresh_token");
        }
        
        // Fall back to server session where we store refresh_token at OAuth callback
        if (refreshToken == null) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                Object rt = session.getAttribute("refresh_token");
                if (rt instanceof String) {
                    refreshToken = (String) rt;
                }
            }
        }
        
        if (refreshToken == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        try {
            // Refresh tokens
            Map<String, String> newTokens = tokenService.refreshTokens(refreshToken);
            
            // Update tokens in session
            request.getSession().setAttribute("access_token", newTokens.get("access_token"));
            
            if (newTokens.containsKey("refresh_token")) {
                String newRt = newTokens.get("refresh_token");
                setRefreshTokenCookie(request, response, newRt);
                request.getSession().setAttribute("refresh_token", newRt);
            }
            
            // Update ID token cookie if a new one was provided
            if (newTokens.containsKey("id_token")) {
                tokenService.setIdTokenCookie(request, response, newTokens.get("id_token"));
            }
            
            // Return new access token to client
            Map<String, String> responseBody = new HashMap<>();
            responseBody.put("access_token", newTokens.get("access_token"));
            responseBody.put("expires_in", newTokens.getOrDefault("expires_in", "3600"));
            
            return ResponseEntity.ok(responseBody);
            
        } catch (Exception e) {
            logger.error("Token refresh failed", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
    
    private void setRefreshTokenCookie(HttpServletRequest request, HttpServletResponse response, String refreshToken) {
        boolean secure = request.isSecure() || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"));
        Cookie cookie = new Cookie("refresh_token", refreshToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(secure);
        cookie.setPath("/");
        cookie.setMaxAge(30 * 24 * 60 * 60); // 30 days
        response.addCookie(cookie);
    }
}
