package com.example.employeesalary.controller;

import com.example.employeesalary.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.view.RedirectView;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * OAuth2 Controller for Google authentication with Google Accounts.
 *
 * Responsibilities:
 * - Starts the OAuth login by redirecting the browser to Google's auth endpoint
 *   with a server-generated state parameter stored in session for CSRF protection.
 * - Handles the OAuth callback, exchanges the authorization code for tokens using
 *   {@link com.example.employeesalary.service.TokenService}, stores access/refresh tokens in
 *   the HTTP session, and sets the HttpOnly {@code id_token} cookie used for authenticating
 *   subsequent API calls.
 * - Finally redirects to the React app's callback route where the frontend calls /api/auth/me.
 */
@Controller
@RequestMapping("/oauth2")
public class OAuthController {

    private static final Logger logger = LoggerFactory.getLogger(OAuthController.class);

    private final TokenService tokenService;

    @Value("${app.oauth2.google.client-id}")
    private String clientId;

    @Value("${app.oauth2.google.redirect-uri}")
    private String redirectUri;

    @Value("${app.oauth2.google.scope}")
    private String scope;

    public OAuthController(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    /**
     * Initiates Google OAuth2 login flow.
     *
     * Behavior:
     * - Clears any existing session/cookies to avoid account mixing.
     * - Creates a fresh session, generates and stores a state token (CSRF protection).
     * - Redirects the browser to Google's authorization endpoint.
     */
    @GetMapping("/login")
    public RedirectView login(HttpServletRequest request, HttpServletResponse response) {
        // Clear any existing session and cookies to prevent account mixing
        tokenService.clearIdTokenCookie(request, response);
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        // Create fresh session for new OAuth flow
        HttpSession newSession = request.getSession(true);
        String state = tokenService.generateState();
        newSession.setAttribute("oauth_state", state);

        String authUrl = buildGoogleAuthUrl(state);
        return new RedirectView(authUrl);
    }

    /**
     * Handles OAuth2 callback from Google.
     *
     * Behavior:
     * - Validates the state parameter against the session value.
     * - Exchanges the code for tokens (access, optional refresh, id_token) via TokenService.
     * - Stores access/refresh tokens in session; sets HttpOnly id_token cookie for API auth.
     * - Redirects to the frontend callback route which triggers /api/auth/me.
     */
    @GetMapping("/callback")
    public void callback(@RequestParam String code,
            @RequestParam String state,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        // Validate state parameter
        String sessionState = (String) request.getSession().getAttribute("oauth_state");
        if (!state.equals(sessionState)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid state parameter");
            return;
        }

        // Clear state from session
        request.getSession().removeAttribute("oauth_state");

        try {
            // Exchange code for tokens
            Map<String, String> tokens = tokenService.exchangeCode(code);

            // Store tokens in session
            request.getSession().setAttribute("access_token", tokens.get("access_token"));
            request.getSession().setAttribute("refresh_token", tokens.get("refresh_token"));
            if (tokens.get("id_token") != null) {
                request.getSession().setAttribute("id_token", tokens.get("id_token"));
            }

            // Set ID token in HTTP-only cookie (dev-friendly Secure toggle)
            tokenService.setIdTokenCookie(request, response, tokens.get("id_token"));

            // Redirect to React frontend OAuth callback page
            response.sendRedirect("http://localhost:3000/oauth/callback");

        } catch (Exception e) {
            logger.error("OAuth2 token exchange failed", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "OAuth2 token exchange failed");
        }
    }

    private String buildGoogleAuthUrl(String state) {
        StringBuilder authUrl = new StringBuilder("https://accounts.google.com/o/oauth2/v2/auth");
        authUrl.append("?client_id=").append(clientId);
        authUrl.append("&redirect_uri=").append(redirectUri);
        authUrl.append("&response_type=code");
        authUrl.append("&scope=").append(scope);
        authUrl.append("&state=").append(state);
        authUrl.append("&access_type=offline");
        authUrl.append("&prompt=select_account"); // Force account picker
        return authUrl.toString();
    }
}
