package com.example.employeesalary.security;

import com.example.employeesalary.service.TokenService;
import com.example.employeesalary.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * Hybrid Authentication Filter.
 *
 * Supports two authentication sources in order of precedence:
 * 1) Internal JWT (email/password login) via {@code Authorization: Bearer <jwt>} header.
 * 2) Google OAuth ID token via HttpOnly cookie named {@code id_token}.
 *
 * If either source yields a valid principal email, an authentication is placed
 * in the {@link SecurityContextHolder} for downstream controllers and security
 * expressions. No response mutation is done here.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final JwtService jwtService;

    public JwtAuthenticationFilter(TokenService tokenService, JwtService jwtService) {
        this.tokenService = tokenService;
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String email = null;

        // Method 1: Try internal JWT token from Authorization header (email/password login)
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String jwtToken = authHeader.substring(7);
            if (jwtService.validateToken(jwtToken)) {
                email = jwtService.extractEmail(jwtToken);
            }
        }

        // Method 2: Try Google ID token from cookie (OAuth login), but only if it's
        // bound to the current HttpSession. This ensures logout (which invalidates the
        // session) fully disables cookie-based auth even if a stale cookie remains.
        if (email == null) {
            String idToken = extractIdTokenFromCookie(request);
            if (idToken != null) {
                jakarta.servlet.http.HttpSession session = request.getSession(false);
                Object sessionIdToken = session != null ? session.getAttribute("id_token") : null;
                if (sessionIdToken instanceof String s && s.equals(idToken) && tokenService.validateIdToken(idToken)) {
                    email = tokenService.extractEmailFromIdToken(idToken);
                }
            }
        }

        // Set authentication if we found a valid email from either method
        if (email != null) {
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    email,
                    null,
                    Collections.emptyList());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extracts Google ID token from the HttpOnly cookie named {@code id_token}.
     */
    private String extractIdTokenFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("id_token".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}
