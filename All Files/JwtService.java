package com.example.employeesalary.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;

/**
 * Service responsible for generating and validating JWT tokens.
 *
 * Uses HS256 symmetric signing with a secret key configured
 * in application.properties. The secret is treated as a plain
 * string, not Base64-encoded.
 */
@Service
public class JwtService {

    private final Key signingKey;
    private final long expirationMinutes;
    private final long clockSkewSeconds = 60; // small tolerance
    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    public JwtService(
            @Value("${app.security.jwt.secret}") String secret,
            @Value("${app.security.jwt.expiration-minutes}") long expirationMinutes) {

        // Use the raw bytes of the secret; make sure it's reasonably long (32+ chars).
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMinutes = expirationMinutes;
    }

    /**
     * Generate a JWT for the given employee id and email.
     */
    public String generateToken(Long employeeId, String email) {
        Instant now = Instant.now();
        Instant expiry = now.plus(expirationMinutes, ChronoUnit.MINUTES);

        return Jwts.builder()
                .claim("employeeId", employeeId)
                .claim("email", email)
                .setSubject(String.valueOf(employeeId))
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiry))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Validate the token signature and expiration.
     */
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (ExpiredJwtException ex) {
            log.debug("JWT expired: {}", ex.getMessage());
            return false;
        } catch (JwtException ex) {
            log.debug("JWT invalid: {}", ex.getMessage());
            return false;
        }
    }

    /**
     * Extract employee id (as Long) from token.
     */
    public Long getEmployeeId(String token) {
        Claims claims = parseClaims(token).getBody();
        Object value = claims.get("employeeId");
        if (value instanceof Number number) {
            return number.longValue();
        }
        return Long.valueOf(claims.getSubject());
    }

    /**
     * Extract email from token.
     */
    public String getEmail(String token) {
        Claims claims = parseClaims(token).getBody();
        return claims.get("email", String.class);
    }

    private Jws<Claims> parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .setAllowedClockSkewSeconds(clockSkewSeconds)
                .build()
                .parseClaimsJws(token);
    }
}
