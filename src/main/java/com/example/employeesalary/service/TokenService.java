package com.example.employeesalary.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for handling OAuth2 token operations with Google.
 * Manages token exchange, validation, and storage.
 */
@Service
public class TokenService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.oauth2.google.client-id}")
    private String clientId;

    @Value("${app.oauth2.google.client-secret}")
    private String clientSecret;

    @Value("${app.oauth2.google.redirect-uri}")
    private String redirectUri;

    @Value("${app.oauth2.google.token-uri}")
    private String tokenUri;

    @Value("${app.oauth2.google.token-info-uri}")
    private String tokenInfoUri;

    public TokenService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Refreshes the access token using the refresh token
     */
    public Map<String, String> refreshTokens(String refreshToken) {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("client_id", clientId);
        params.add("client_secret", clientSecret);
        params.add("refresh_token", refreshToken);
        params.add("grant_type", "refresh_token");

        Map<String, Object> response = restTemplate.postForObject(tokenUri, params, Map.class);

        if (response == null || !response.containsKey("access_token")) {
            throw new RuntimeException("Failed to refresh token");
        }

        Map<String, String> tokens = new HashMap<>();
        tokens.put("access_token", String.valueOf(response.get("access_token")));
        // Google may return a new refresh token (optional)
        Object refreshTokenObj = response.get("refresh_token");
        tokens.put("refresh_token", refreshTokenObj != null ? String.valueOf(refreshTokenObj) : refreshToken);
        Object idTokenObj = response.get("id_token");
        if (idTokenObj != null) {
            tokens.put("id_token", String.valueOf(idTokenObj));
        }
        Object expiresInObj = response.get("expires_in");
        if (expiresInObj != null) {
            tokens.put("expires_in", String.valueOf(expiresInObj));
        }

        return tokens;
    }

    /**
     * Extracts token expiration time from JWT
     */
    private long getTokenExpiration(String token) {
        if (token == null || token.isEmpty())
            return 0;

        String[] parts = token.split("\\.");
        if (parts.length < 2)
            return 0;

        try {
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]));
            JsonNode jsonNode = objectMapper.readTree(payload);
            return jsonNode.get("exp").asLong() * 1000; // Convert to milliseconds
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Checks if token is expired or about to expire (within 5 minutes)
     */
    public boolean isTokenExpiredOrAboutToExpire(String token) {
        if (token == null || token.isEmpty())
            return true;

        long expiration = getTokenExpiration(token);
        if (expiration == 0)
            return true;

        // Consider token expired if it will expire in the next 5 minutes
        return expiration - System.currentTimeMillis() < 300000; // 5 minutes in milliseconds
    }

    /**
     * Generates a secure random state parameter for OAuth2 flow.
     */
    public String generateState() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Exchanges authorization code for access, refresh, and ID tokens.
     */
    public Map<String, String> exchangeCode(String code) {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("client_id", clientId);
        params.add("client_secret", clientSecret);
        params.add("code", code);
        params.add("grant_type", "authorization_code");
        params.add("redirect_uri", redirectUri);

        Map<String, Object> response = restTemplate.postForObject(tokenUri, params, Map.class);

        Map<String, String> tokens = new HashMap<>();
        tokens.put("access_token", String.valueOf(response.get("access_token")));
        Object refreshTokenObj = response.get("refresh_token");
        if (refreshTokenObj != null) {
            tokens.put("refresh_token", String.valueOf(refreshTokenObj));
        }
        Object idTokenObj = response.get("id_token");
        if (idTokenObj != null) {
            tokens.put("id_token", String.valueOf(idTokenObj));
        }

        return tokens;
    }

    /**
     * Validates ID token with Google's tokeninfo endpoint.
     * Checks:
     * 1. Audience matches Client ID
     * 2. Token is not expired
     * 3. Issuer is Google
     */
    public boolean validateIdToken(String idToken) {
        try {
            String url = tokenInfoUri + "?id_token=" + idToken;
            JsonNode response = restTemplate.getForObject(url, JsonNode.class);

            if (response == null)
                return false;

            // Check Audience (must match our Client ID)
            if (!clientId.equals(response.get("aud").asText())) {
                return false;
            }

            // Check Expiry
            if (response.get("exp").asInt() <= (System.currentTimeMillis() / 1000)) {
                return false;
            }

            // Check Issuer (must be accounts.google.com or https://accounts.google.com)
            String issuer = response.get("iss").asText();
            if (!"accounts.google.com".equals(issuer) && !"https://accounts.google.com".equals(issuer)) {
                return false;
            }

            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Validates access token with Google's tokeninfo endpoint.
     */
    public boolean validateAccessToken(String accessToken) {
        try {
            String url = tokenInfoUri + "?access_token=" + accessToken;
            JsonNode response = restTemplate.getForObject(url, JsonNode.class);

            return response != null &&
                    clientId.equals(response.get("aud").asText()) &&
                    response.get("exp").asInt() > (System.currentTimeMillis() / 1000);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Sets ID token in HTTP-only cookie.
     */
    public void setIdTokenCookie(HttpServletResponse response, String idToken) {
        response.addHeader("Set-Cookie",
                "id_token=" + idToken + "; Path=/; HttpOnly; Secure; SameSite=Strict; Max-Age=3600");
    }

    /**
     * Clears ID token cookie.
     */
    public void clearIdTokenCookie(HttpServletResponse response) {
        // Clear both secure and non-secure variants to cover all cases
        response.addHeader("Set-Cookie",
                "id_token=; Path=/; HttpOnly; SameSite=Strict; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT");
        response.addHeader("Set-Cookie",
                "id_token=; Path=/; HttpOnly; Secure; SameSite=Strict; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT");
    }

    /**
     * Determines whether the current request should be treated as secure.
     * Considers HTTPS and common proxy header X-Forwarded-Proto.
     */
    private boolean isSecureRequest(HttpServletRequest request) {
        if (request == null) return true; // default to secure when unknown
        String xfp = request.getHeader("X-Forwarded-Proto");
        return request.isSecure() || (xfp != null && "https".equalsIgnoreCase(xfp));
    }

    /**
     * Overload that sets ID token cookie with a dev-friendly Secure toggle.
     */
    public void setIdTokenCookie(HttpServletRequest request, HttpServletResponse response, String idToken) {
        boolean secure = isSecureRequest(request);
        String cookie = "id_token=" + idToken + 
                "; Path=/; HttpOnly; " + (secure ? "Secure; " : "") + "SameSite=Strict; Max-Age=3600";
        response.addHeader("Set-Cookie", cookie);
    }

    /**
     * Overload that clears ID token cookie with Expires and a dev-friendly Secure toggle.
     */
    public void clearIdTokenCookie(HttpServletRequest request, HttpServletResponse response) {
        // Always emit host-only and Domain variants, with and without Secure
        String host = request != null ? request.getServerName() : null;

        // Host-only deletion
        response.addHeader("Set-Cookie",
                "id_token=; Path=/; HttpOnly; SameSite=Strict; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT");
        response.addHeader("Set-Cookie",
                "id_token=; Path=/; HttpOnly; Secure; SameSite=Strict; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT");

        // Domain-qualified deletion (if host is known)
        if (host != null && !host.isBlank()) {
            response.addHeader("Set-Cookie",
                    "id_token=; Path=/; HttpOnly; SameSite=Strict; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT; Domain=" + host);
            response.addHeader("Set-Cookie",
                    "id_token=; Path=/; HttpOnly; Secure; SameSite=Strict; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT; Domain=" + host);
        }
    }

    /**
     * Extracts the email from the Google ID token.
     */
    public String extractEmailFromIdToken(String idToken) {
        try {
            String url = tokenInfoUri + "?id_token=" + idToken;
            JsonNode response = restTemplate.getForObject(url, JsonNode.class);
            if (response != null && response.has("email")) {
                return response.get("email").asText();
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Extracts given name (first name) from Google ID token.
     */
    public String extractGivenNameFromIdToken(String idToken) {
        try {
            String url = tokenInfoUri + "?id_token=" + idToken;
            JsonNode response = restTemplate.getForObject(url, JsonNode.class);
            return response != null && response.has("given_name")
                    ? response.get("given_name").asText()
                    : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Extracts family name (last name) from Google ID token.
     */
    public String extractFamilyNameFromIdToken(String idToken) {
        try {
            String url = tokenInfoUri + "?id_token=" + idToken;
            JsonNode response = restTemplate.getForObject(url, JsonNode.class);
            return response != null && response.has("family_name")
                    ? response.get("family_name").asText()
                    : null;
        } catch (Exception e) {
            return null;
        }
    }
}
