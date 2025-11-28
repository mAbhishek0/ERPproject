package com.example.employeesalary.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Service;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.KeyFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Base64;

/**
 * Service responsible for generating and validating JWT tokens
 * and for checking BCrypt passwords.
 *
 * Layer: Service
 */
@Service
public class JwtService {

    private final PrivateKey privateKey;
    private final PublicKey publicKey;
    private final long expirationMinutes;

    public JwtService() {
        try {
            // Determine keystore location under user home
            Path keyDir = Path.of(System.getProperty("user.home"), ".employee-salary-service", "keys");
            Path privPath = keyDir.resolve("jwt_private.pem");
            Path pubPath = keyDir.resolve("jwt_public.pem");

            if (Files.exists(privPath) && Files.exists(pubPath)) {
                this.privateKey = loadPrivateKey(privPath);
                this.publicKey = loadPublicKey(pubPath);
            } else {
                KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
                kpg.initialize(2048);
                KeyPair kp = kpg.generateKeyPair();
                this.privateKey = kp.getPrivate();
                this.publicKey = kp.getPublic();
                // Persist to disk for reuse across restarts
                if (!Files.exists(keyDir)) {
                    Files.createDirectories(keyDir);
                }
                writePrivateKeyPem(privPath, privateKey);
                writePublicKeyPem(pubPath, publicKey);
            }
            this.expirationMinutes = 60L;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to initialize or persist RSA key pair for JWT", e);
        }
    }

    /**
     * Generate a JWT token for a given employee id and email.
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
                .signWith(privateKey, SignatureAlgorithm.RS256)
                .compact();
    }

    /**
     * Validate the token signature and expiration.
     */
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    /**
     * Extract employee id from token.
     */
    public Long extractEmployeeId(String token) {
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
    public String extractEmail(String token) {
        Claims claims = parseClaims(token).getBody();
        return claims.get("email", String.class);
    }

    private Jws<Claims> parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(publicKey)
                .build()
                .parseClaimsJws(token);
    }

    // ===== Key load/save helpers (PEM, PKCS#8 private, X.509 public) =====
    private static PrivateKey loadPrivateKey(Path path) throws Exception {
        String pem = Files.readString(path, StandardCharsets.UTF_8);
        String sanitized = pem.replaceAll("-----BEGIN (.*)-----", "")
                .replaceAll("-----END (.*)-----", "")
                .replaceAll("\\s", "");
        byte[] der = Base64.getDecoder().decode(sanitized);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(der);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return kf.generatePrivate(spec);
    }

    private static PublicKey loadPublicKey(Path path) throws Exception {
        String pem = Files.readString(path, StandardCharsets.UTF_8);
        String sanitized = pem.replaceAll("-----BEGIN (.*)-----", "")
                .replaceAll("-----END (.*)-----", "")
                .replaceAll("\\s", "");
        byte[] der = Base64.getDecoder().decode(sanitized);
        X509EncodedKeySpec spec = new X509EncodedKeySpec(der);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return kf.generatePublic(spec);
    }

    private static void writePrivateKeyPem(Path path, PrivateKey key) throws Exception {
        byte[] der = key.getEncoded();
        String base64 = Base64.getEncoder().encodeToString(der);
        String wrapped = wrapPem(base64, "PRIVATE KEY");
        Files.writeString(path, wrapped, StandardCharsets.UTF_8);
    }

    private static void writePublicKeyPem(Path path, PublicKey key) throws Exception {
        byte[] der = key.getEncoded();
        String base64 = Base64.getEncoder().encodeToString(der);
        String wrapped = wrapPem(base64, "PUBLIC KEY");
        Files.writeString(path, wrapped, StandardCharsets.UTF_8);
    }

    private static String wrapPem(String base64, String type) {
        StringBuilder sb = new StringBuilder();
        sb.append("-----BEGIN ").append(type).append("-----\n");
        for (int i = 0; i < base64.length(); i += 64) {
            sb.append(base64, i, Math.min(i + 64, base64.length())).append('\n');
        }
        sb.append("-----END ").append(type).append("-----\n");
        return sb.toString();
    }
}
